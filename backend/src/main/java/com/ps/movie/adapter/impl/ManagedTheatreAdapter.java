package com.ps.movie.adapter.impl;

import com.ps.movie.adapter.PartnerAdapter;
import com.ps.movie.entity.*;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ManagedTheatreAdapter implements PartnerAdapter {

    private final ShowRepository showRepository;
    private final SeatLayoutRepository seatLayoutRepository;
    private final BookingRepository bookingRepository;
    private final BookedSeatRepository bookedSeatRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "seat:lock:";

    @Override
    public String getPartnerType() {
        return "MANAGED";
    }

    @Override
    public LockSeatsResponse lockSeats(LockSeatsRequest request) {
        String lockId = UUID.randomUUID().toString();
        String showKey = LOCK_PREFIX + request.showId();

        Set<String> alreadyLocked = new HashSet<>();
        for (String seatId : request.seatIds()) {
            String lockKey = showKey + ":" + seatId;
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockId, Duration.ofMinutes(request.lockTtlMinutes()));
            if (!acquired) {
                alreadyLocked.add(seatId);
            }
        }

        if (!alreadyLocked.isEmpty()) {
            for (String seatId : request.seatIds()) {
                if (!alreadyLocked.contains(seatId)) {
                    redisTemplate.delete(showKey + ":" + seatId);
                }
            }
            return new LockSeatsResponse(false, null, List.of(),
                    "Seats already locked: " + String.join(", ", alreadyLocked));
        }

        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> new RuntimeException("Show not found"));

        List<UUID> bookedIds = bookedSeatRepository.findBookedSeatIdsByShowId(request.showId());
        for (String seatId : request.seatIds()) {
            UUID seatUid = UUID.fromString(seatId);
            if (bookedIds.contains(seatUid)) {
                for (String s : request.seatIds()) {
                    redisTemplate.delete(showKey + ":" + s);
                }
                return new LockSeatsResponse(false, null, List.of(),
                        "Seat already booked: " + seatId);
            }
        }

        return new LockSeatsResponse(true, lockId, request.seatIds(),
                "Seats locked for " + request.lockTtlMinutes() + " minutes");
    }

    @Override
    public ReleaseSeatsResponse releaseSeats(ReleaseSeatsRequest request) {
        String showKey = LOCK_PREFIX + request.showId();
        for (String seatId : request.seatIds()) {
            String lockKey = showKey + ":" + seatId;
            String currentLock = redisTemplate.opsForValue().get(lockKey);
            if (request.lockId().equals(currentLock)) {
                redisTemplate.delete(lockKey);
            }
        }
        return new ReleaseSeatsResponse(true, "Seats released successfully");
    }

    @Override
    public ConfirmBookingResponse confirmBooking(ConfirmBookingRequest request) {
        String showKey = LOCK_PREFIX + request.showId();
        String bookingRef = "PSM" + System.currentTimeMillis()
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> new RuntimeException("Show not found"));

        for (String seatId : request.seatIds()) {
            String lockKey = showKey + ":" + seatId;
            String currentLock = redisTemplate.opsForValue().get(lockKey);
            if (!request.lockId().equals(currentLock)) {
                return new ConfirmBookingResponse(false, null, null,
                        "Lock expired for seat: " + seatId);
            }
        }

        BigDecimal totalAmount = show.getBasePrice().multiply(BigDecimal.valueOf(request.seatIds().size()));
        BigDecimal convenienceFee = totalAmount.multiply(new BigDecimal("0.02"));
        BigDecimal finalAmount = totalAmount.add(convenienceFee);

        User user = new User();
        user.setId(request.userId());

        Booking booking = Booking.builder()
                .bookingReference(bookingRef)
                .user(user)
                .show(show)
                .totalAmount(totalAmount)
                .convenienceFee(convenienceFee)
                .finalAmount(finalAmount)
                .status(Booking.BookingStatus.CONFIRMED)
                .build();
        booking = bookingRepository.save(booking);

        List<SeatLayout> allSeats = seatLayoutRepository.findByScreenIdAndIsActiveTrue(show.getScreen().getId());
        for (String seatId : request.seatIds()) {
            UUID seatUid = UUID.fromString(seatId);
            SeatLayout seat = allSeats.stream()
                    .filter(s -> s.getId().equals(seatUid))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));

            BookedSeat bs = BookedSeat.builder()
                    .booking(booking)
                    .seat(seat)
                    .price(show.getBasePrice())
                    .status(BookedSeat.BookedSeatStatus.CONFIRMED)
                    .build();
            bookedSeatRepository.save(bs);
        }

        for (String seatId : request.seatIds()) {
            redisTemplate.delete(showKey + ":" + seatId);
        }

        return new ConfirmBookingResponse(true, bookingRef, null, "Booking confirmed");
    }

    @Override
    public CancelBookingResponse cancelBooking(CancelBookingRequest request) {
        Booking booking = bookingRepository.findByBookingReference(request.bookingReference())
                .orElse(null);
        if (booking == null) {
            return new CancelBookingResponse(false, "Booking not found");
        }
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        List<BookedSeat> bookedSeats = bookedSeatRepository.findByBookingId(booking.getId());
        for (BookedSeat bs : bookedSeats) {
            bs.setStatus(BookedSeat.BookedSeatStatus.CANCELLED);
            bookedSeatRepository.save(bs);
        }

        return new CancelBookingResponse(true, "Booking cancelled successfully");
    }

    @Override
    public List<Map<String, Object>> getShows(UUID movieId, UUID cityId, String date) {
        return List.of();
    }

    @Override
    public Map<String, Object> getSeatLayout(UUID showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));
        List<SeatLayout> seats = seatLayoutRepository.findByScreenIdAndIsActiveTrue(show.getScreen().getId());
        List<UUID> bookedIds = bookedSeatRepository.findBookedSeatIdsByShowId(showId);

        Map<String, Object> layout = new LinkedHashMap<>();
        layout.put("showId", showId.toString());
        layout.put("totalSeats", seats.size());
        layout.put("availableSeats", seats.size() - bookedIds.size());
        layout.put("bookedSeats", bookedIds.stream().map(UUID::toString).collect(Collectors.toList()));
        layout.put("seats", seats.stream().map(s -> {
            Map<String, Object> seatMap = new LinkedHashMap<>();
            seatMap.put("id", s.getId().toString());
            seatMap.put("row", s.getRowLabel());
            seatMap.put("number", s.getSeatNumber());
            seatMap.put("type", s.getSeatType().name());
            seatMap.put("price", show.getBasePrice());
            seatMap.put("isBooked", bookedIds.contains(s.getId()));
            return seatMap;
        }).collect(Collectors.toList()));
        return layout;
    }

    @Override
    public Map<String, Object> getBooking(String bookingId) {
        Booking booking = bookingRepository.findByBookingReference(bookingId)
                .orElse(null);
        if (booking == null) return Map.of("error", "Booking not found");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("bookingReference", booking.getBookingReference());
        data.put("status", booking.getStatus().name());
        data.put("totalAmount", booking.getTotalAmount());
        data.put("finalAmount", booking.getFinalAmount());
        data.put("bookedAt", booking.getBookedAt());
        return data;
    }

    @Override
    public boolean isHealthy() {
        return true;
    }
}
