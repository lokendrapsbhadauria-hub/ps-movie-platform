package com.ps.movie.service;

import com.ps.movie.dto.*;
import com.ps.movie.entity.*;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PartnerDashboardService {

    private final TheatrePartnerRepository partnerRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;

    public Map<String, Object> getDashboardStats(UUID partnerId) {
        List<Theatre> theatres = theatreRepository.findByPartnerId(partnerId);
        List<UUID> theatreIds = theatres.stream().map(Theatre::getId).collect(Collectors.toList());
        List<Screen> screens = screenRepository.findByTheatreIdIn(theatreIds);
        List<Show> shows = showRepository.findByScreenTheatreIdIn(theatreIds);
        List<Booking> allBookings = bookingRepository.findByShowIn(shows);

        BigDecimal totalRevenue = allBookings.stream()
                .map(Booking::getFinalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal todayRevenue = allBookings.stream()
                .filter(b -> b.getBookedAt().toLocalDate().equals(LocalDate.now()))
                .map(Booking::getFinalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long todayBookings = allBookings.stream()
                .filter(b -> b.getBookedAt().toLocalDate().equals(LocalDate.now()))
                .count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTheatres", theatres.size());
        stats.put("totalScreens", screens.size());
        stats.put("totalShows", shows.size());
        stats.put("totalBookings", allBookings.size());
        stats.put("totalRevenue", totalRevenue);
        stats.put("todayBookings", todayBookings);
        stats.put("todayRevenue", todayRevenue);
        return stats;
    }

    public List<TheatreResponse> getMyTheatres(UUID partnerId) {
        return theatreRepository.findByPartnerId(partnerId).stream()
                .map(t -> TheatreResponse.builder()
                        .id(t.getId().toString())
                        .partnerId(t.getPartner().getId().toString())
                        .cityName(t.getCity().getName())
                        .name(t.getName())
                        .address(t.getAddress())
                        .latitude(t.getLatitude())
                        .longitude(t.getLongitude())
                        .contactPhone(t.getContactPhone())
                        .totalScreens(t.getTotalScreens())
                        .build())
                .collect(Collectors.toList());
    }

    public List<ScreenResponse> getMyScreens(UUID partnerId) {
        List<Theatre> theatres = theatreRepository.findByPartnerId(partnerId);
        List<UUID> theatreIds = theatres.stream().map(Theatre::getId).collect(Collectors.toList());
        return screenRepository.findByTheatreIdIn(theatreIds).stream()
                .map(s -> ScreenResponse.builder()
                        .id(s.getId().toString())
                        .theatreId(s.getTheatre().getId().toString())
                        .name(s.getName())
                        .totalSeats(s.getTotalSeats())
                        .screenType(s.getScreenType().name())
                        .hasDolbyAtmos(s.getHasDolbyAtmos())
                        .hasImax(s.getHasImax())
                        .has3d(s.getHas3d())
                        .build())
                .collect(Collectors.toList());
    }

    public List<ShowResponse> getMyShows(UUID partnerId) {
        List<Theatre> theatres = theatreRepository.findByPartnerId(partnerId);
        List<UUID> theatreIds = theatres.stream().map(Theatre::getId).collect(Collectors.toList());
        return showRepository.findByScreenTheatreIdIn(theatreIds).stream()
                .map(s -> ShowResponse.builder()
                        .id(s.getId().toString())
                        .movieId(s.getMovie().getId().toString())
                        .movieTitle(s.getMovie().getTitle())
                        .theatreId(s.getScreen().getTheatre().getId().toString())
                        .theatreName(s.getScreen().getTheatre().getName())
                        .screenName(s.getScreen().getName())
                        .showDate(s.getShowDate())
                        .showTime(s.getShowTime())
                        .language(s.getLanguage())
                        .basePrice(s.getBasePrice())
                        .build())
                .collect(Collectors.toList());
    }

    public List<BookingResponse> getMyBookings(UUID partnerId) {
        List<Theatre> theatres = theatreRepository.findByPartnerId(partnerId);
        List<UUID> theatreIds = theatres.stream().map(Theatre::getId).collect(Collectors.toList());
        List<Show> shows = showRepository.findByScreenTheatreIdIn(theatreIds);
        return bookingRepository.findByShowIn(shows).stream()
                .map(b -> BookingResponse.builder()
                        .id(b.getId().toString())
                        .bookingReference(b.getBookingReference())
                        .movieTitle(b.getShow().getMovie().getTitle())
                        .theatreName(b.getShow().getScreen().getTheatre().getName())
                        .screenName(b.getShow().getScreen().getName())
                        .showDateTime(java.time.LocalDateTime.of(b.getShow().getShowDate(), b.getShow().getShowTime()))
                        .language(b.getShow().getLanguage())
                        .totalAmount(b.getTotalAmount())
                        .convenienceFee(b.getConvenienceFee())
                        .finalAmount(b.getFinalAmount())
                        .status(b.getStatus().name())
                        .bookedAt(b.getBookedAt())
                        .expiresAt(b.getExpiresAt())
                        .build())
                .collect(Collectors.toList());
    }
}
