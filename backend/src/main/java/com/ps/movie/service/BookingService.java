package com.ps.movie.service;

import com.ps.movie.dto.BookingRequest;
import com.ps.movie.dto.BookingResponse;
import com.ps.movie.dto.SeatResponse;
import com.ps.movie.entity.*;
import com.ps.movie.event.BookingEvent;
import com.ps.movie.event.NotificationEvent;
import com.ps.movie.event.PaymentEvent;
import com.ps.movie.exception.BadRequestException;
import com.ps.movie.exception.BookingException;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.exception.SeatUnavailableException;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookedSeatRepository bookedSeatRepository;
    private final ShowRepository showRepository;
    private final SeatLayoutRepository seatLayoutRepository;
    private final UserRepository userRepository;
    private final MessageProducer messageProducer;

    @Value("${app.booking.timeout-minutes:10}")
    private int bookingTimeoutMinutes;

    @Value("${app.booking.max-seats-per-booking:10}")
    private int maxSeatsPerBooking;

    @Value("${app.payment.convenience-fee-percent:2.5}")
    private double convenienceFeePercent;

    @Transactional
    public BookingResponse createBooking(UUID userId, BookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));

        if (request.getSeatIds().size() > maxSeatsPerBooking) {
            throw new BookingException("Cannot book more than " + maxSeatsPerBooking + " seats");
        }

        List<SeatLayout> seats = seatLayoutRepository.findAllById(request.getSeatIds());
        if (seats.size() != request.getSeatIds().size()) {
            throw new BadRequestException("Some seats not found");
        }

        List<UUID> bookedSeatIds = bookedSeatRepository.findBookedSeatIdsByShowId(show.getId());
        List<SeatLayout> unavailableSeats = seats.stream()
                .filter(seat -> bookedSeatIds.contains(seat.getId()))
                .collect(Collectors.toList());

        if (!unavailableSeats.isEmpty()) {
            String seatLabels = unavailableSeats.stream()
                    .map(s -> s.getRowLabel() + s.getSeatNumber())
                    .collect(Collectors.joining(", "));
            throw new SeatUnavailableException("Seats already booked: " + seatLabels);
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<BookedSeat> bookedSeats = new ArrayList<>();
        List<String> seatLabels = new ArrayList<>();

        for (SeatLayout seat : seats) {
            BigDecimal seatPrice = show.getBasePrice().multiply(seat.getPriceMultiplier());
            totalAmount = totalAmount.add(seatPrice);
            seatLabels.add(seat.getRowLabel() + seat.getSeatNumber());

            BookedSeat bookedSeat = BookedSeat.builder()
                    .seat(seat)
                    .price(seatPrice)
                    .status(BookedSeat.BookedSeatStatus.RESERVED)
                    .build();
            bookedSeats.add(bookedSeat);
        }

        BigDecimal convenienceFee = totalAmount
                .multiply(BigDecimal.valueOf(convenienceFeePercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal finalAmount = totalAmount.add(convenienceFee);

        String bookingReference = generateBookingReference();

        Booking booking = Booking.builder()
                .user(user)
                .show(show)
                .bookingReference(bookingReference)
                .totalAmount(totalAmount)
                .convenienceFee(convenienceFee)
                .finalAmount(finalAmount)
                .status(Booking.BookingStatus.PENDING)
                .expiresAt(LocalDateTime.now().plusMinutes(bookingTimeoutMinutes))
                .build();

        booking = bookingRepository.save(booking);

        for (BookedSeat bookedSeat : bookedSeats) {
            bookedSeat.setBooking(booking);
        }
        bookedSeatRepository.saveAll(bookedSeats);

        booking.setBookedSeats(bookedSeats);
        booking = bookingRepository.save(booking);

        try {
            messageProducer.sendBookingEvent("CREATED", BookingEvent.builder()
                    .bookingId(booking.getId())
                    .bookingReference(bookingReference)
                    .userId(userId)
                    .userEmail(user.getEmail())
                    .showId(show.getId())
                    .movieTitle(show.getMovie().getTitle())
                    .theatreName(show.getScreen().getTheatre().getName())
                    .seatLabels(seatLabels)
                    .totalAmount(totalAmount)
                    .finalAmount(finalAmount)
                    .status("PENDING")
                    .build());
        } catch (Exception e) {
            log.warn("Failed to send booking created event: {}", e.getMessage());
        }

        return mapToBookingResponse(booking);
    }

    @Transactional
    public BookingResponse confirmBooking(UUID bookingId, String paymentId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new BookingException("Booking is not in pending state");
        }

        if (booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            cancelBooking(bookingId);
            throw new BookingException("Booking has expired");
        }

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setPaymentId(paymentId);

        booking.getBookedSeats().forEach(seat ->
                seat.setStatus(BookedSeat.BookedSeatStatus.CONFIRMED));

        booking = bookingRepository.save(booking);

        try {
            List<String> seatLabels = booking.getBookedSeats().stream()
                    .map(bs -> bs.getSeat().getRowLabel() + bs.getSeat().getSeatNumber())
                    .collect(Collectors.toList());

            messageProducer.sendBookingEvent("CONFIRMED", BookingEvent.builder()
                    .bookingId(booking.getId())
                    .bookingReference(booking.getBookingReference())
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .showId(booking.getShow().getId())
                    .movieTitle(booking.getShow().getMovie().getTitle())
                    .theatreName(booking.getShow().getScreen().getTheatre().getName())
                    .seatLabels(seatLabels)
                    .totalAmount(booking.getTotalAmount())
                    .finalAmount(booking.getFinalAmount())
                    .status("CONFIRMED")
                    .paymentId(paymentId)
                    .build());

            messageProducer.sendNotificationEvent(NotificationEvent.builder()
                    .type("BOOKING_CONFIRMED")
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .subject("Booking Confirmed - " + booking.getBookingReference())
                    .message("Your booking for " + booking.getShow().getMovie().getTitle()
                            + " at " + booking.getShow().getScreen().getTheatre().getName()
                            + " has been confirmed. Seats: " + String.join(", ", seatLabels))
                    .channel("EMAIL")
                    .build());

            messageProducer.sendPaymentEvent("PAYMENT_SUCCESS", PaymentEvent.builder()
                    .eventType("PAYMENT_SUCCESS")
                    .bookingId(booking.getId())
                    .bookingReference(booking.getBookingReference())
                    .userId(booking.getUser().getId())
                    .amount(booking.getFinalAmount())
                    .paymentMethod("CARD")
                    .transactionId(paymentId)
                    .status("SUCCESS")
                    .build());
        } catch (Exception e) {
            log.warn("Failed to send booking confirmed events: {}", e.getMessage());
        }

        return mapToBookingResponse(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BookingException("Booking is already cancelled");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());

        booking.getBookedSeats().forEach(seat ->
                seat.setStatus(BookedSeat.BookedSeatStatus.CANCELLED));

        booking = bookingRepository.save(booking);

        try {
            messageProducer.sendBookingEvent("CANCELLED", BookingEvent.builder()
                    .bookingId(booking.getId())
                    .bookingReference(booking.getBookingReference())
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .showId(booking.getShow().getId())
                    .movieTitle(booking.getShow().getMovie().getTitle())
                    .finalAmount(booking.getFinalAmount())
                    .status("CANCELLED")
                    .message("Booking " + booking.getBookingReference() + " cancelled")
                    .build());

            messageProducer.sendNotificationEvent(NotificationEvent.builder()
                    .type("BOOKING_CANCELLED")
                    .userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .subject("Booking Cancelled - " + booking.getBookingReference())
                    .message("Your booking " + booking.getBookingReference() + " has been cancelled.")
                    .channel("EMAIL")
                    .build());
        } catch (Exception e) {
            log.warn("Failed to send booking cancelled events: {}", e.getMessage());
        }

        return mapToBookingResponse(booking);
    }

    public BookingResponse getBookingById(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return mapToBookingResponse(booking);
    }

    public BookingResponse getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return mapToBookingResponse(booking);
    }

    public List<BookingResponse> getUserBookings(UUID userId) {
        return bookingRepository.findBookingsByUserIdOrderByDate(userId)
                .stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void expirePendingBookings() {
        List<Booking> expiredBookings = bookingRepository
                .findExpiredPendingBookings(LocalDateTime.now());

        for (Booking booking : expiredBookings) {
            booking.setStatus(Booking.BookingStatus.CANCELLED);
            booking.getBookedSeats().forEach(seat ->
                    seat.setStatus(BookedSeat.BookedSeatStatus.CANCELLED));
            bookingRepository.save(booking);
        }
    }

    private String generateBookingReference() {
        return "PS" + System.currentTimeMillis() % 1000000;
    }

    private BookingResponse mapToBookingResponse(Booking booking) {
        List<SeatResponse> seatResponses = booking.getBookedSeats().stream()
                .map(bs -> SeatResponse.builder()
                        .id(bs.getSeat().getId().toString())
                        .rowLabel(bs.getSeat().getRowLabel())
                        .seatNumber(bs.getSeat().getSeatNumber())
                        .seatType(bs.getSeat().getSeatType().name())
                        .price(bs.getPrice())
                        .isAvailable(bs.getStatus() == BookedSeat.BookedSeatStatus.CANCELLED)
                        .build())
                .collect(Collectors.toList());

        return BookingResponse.builder()
                .id(booking.getId().toString())
                .bookingReference(booking.getBookingReference())
                .movieTitle(booking.getShow().getMovie().getTitle())
                .theatreName(booking.getShow().getScreen().getTheatre().getName())
                .screenName(booking.getShow().getScreen().getName())
                .showDateTime(LocalDateTime.of(
                        booking.getShow().getShowDate(),
                        booking.getShow().getShowTime()))
                .language(booking.getShow().getLanguage())
                .seats(seatResponses)
                .totalAmount(booking.getTotalAmount())
                .convenienceFee(booking.getConvenienceFee())
                .discountAmount(booking.getDiscountAmount())
                .finalAmount(booking.getFinalAmount())
                .status(booking.getStatus().name())
                .bookedAt(booking.getBookedAt())
                .expiresAt(booking.getExpiresAt())
                .build();
    }
}
