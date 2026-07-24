package com.ps.movie.service;

import com.ps.movie.dto.*;
import com.ps.movie.entity.*;
import com.ps.movie.exception.BadRequestException;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final TheatrePartnerRepository partnerRepository;
    private final ScreenRepository screenRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final PasswordEncoder passwordEncoder;

    // ── Dashboard Stats ──────────────────────────────────────────

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalMovies", movieRepository.findByIsActiveTrue().size());
        stats.put("totalTheatres", theatreRepository.findAll().size());
        stats.put("totalScreens", screenRepository.findAll().size());
        stats.put("totalShows", showRepository.findAll().size());
        stats.put("totalUsers", userRepository.findAll().size());
        stats.put("totalPartners", partnerRepository.findAll().size());
        stats.put("totalBookings", bookingRepository.findAll().size());
        return stats;
    }

    // ── Movies CRUD ──────────────────────────────────────────────

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .genre(request.getGenre())
                .languages(request.getLanguages() != null ? request.getLanguages() : List.of())
                .releaseDate(request.getReleaseDate())
                .endDate(request.getEndDate())
                .director(request.getDirector())
                .castMembers(request.getCastMembers() != null ? request.getCastMembers() : List.of())
                .posterUrl(request.getPosterUrl())
                .trailerUrl(request.getTrailerUrl())
                .rating(request.getRating())
                .isActive(true)
                .build();
        movie = movieRepository.save(movie);
        return mapToMovieResponse(movie);
    }

    @Transactional
    public MovieResponse updateMovie(UUID id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setGenre(request.getGenre());
        if (request.getLanguages() != null) movie.setLanguages(request.getLanguages());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setEndDate(request.getEndDate());
        movie.setDirector(request.getDirector());
        if (request.getCastMembers() != null) movie.setCastMembers(request.getCastMembers());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());
        movie.setRating(request.getRating());
        movie = movieRepository.save(movie);
        return mapToMovieResponse(movie);
    }

    @Transactional
    public void deleteMovie(UUID id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        movie.setIsActive(false);
        movieRepository.save(movie);
    }

    // ── Theatres CRUD ────────────────────────────────────────────

    public List<TheatreResponse> getAllTheatres() {
        return theatreRepository.findAll().stream()
                .map(this::mapToTheatreResponse)
                .collect(Collectors.toList());
    }

    // ── Screens CRUD ─────────────────────────────────────────────

    public List<ScreenResponse> getAllScreens() {
        return screenRepository.findAll().stream()
                .map(this::mapToScreenResponse)
                .collect(Collectors.toList());
    }

    // ── Shows CRUD ───────────────────────────────────────────────

    public List<ShowResponse> getAllShows() {
        return showRepository.findAll().stream()
                .map(this::mapToShowResponse)
                .collect(Collectors.toList());
    }

    // ── Partners ─────────────────────────────────────────────────

    public List<Map<String, Object>> getAllPartners() {
        return partnerRepository.findAll().stream().map(p -> {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("id", p.getId().toString());
            data.put("companyName", p.getCompanyName());
            data.put("contactPerson", p.getContactPerson());
            data.put("email", p.getEmail());
            data.put("phone", p.getPhone());
            data.put("isVerified", p.getIsVerified());
            data.put("isActive", p.getIsActive());
            data.put("commissionRate", p.getCommissionRate());
            return data;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> verifyPartner(UUID partnerId) {
        TheatrePartner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));
        partner.setIsVerified(true);
        partnerRepository.save(partner);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", partner.getId().toString());
        result.put("companyName", partner.getCompanyName());
        result.put("isVerified", true);
        return result;
    }

    @Transactional
    public Map<String, Object> createPartner(PartnerRegisterRequest request) {
        if (partnerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Partner email already registered");
        }
        TheatrePartner partner = TheatrePartner.builder()
                .companyName(request.getCompanyName())
                .contactPerson(request.getContactPerson())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .commissionRate(request.getCommissionRate() != null ? request.getCommissionRate() : new java.math.BigDecimal("10.00"))
                .isVerified(true)
                .isActive(true)
                .build();
        partner = partnerRepository.save(partner);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", partner.getId().toString());
        data.put("companyName", partner.getCompanyName());
        data.put("contactPerson", partner.getContactPerson());
        data.put("email", partner.getEmail());
        data.put("phone", partner.getPhone());
        data.put("isVerified", true);
        data.put("commissionRate", partner.getCommissionRate());
        return data;
    }

    // ── Bookings ─────────────────────────────────────────────────

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    // ── Mappers ──────────────────────────────────────────────────

    private MovieResponse mapToMovieResponse(Movie m) {
        return MovieResponse.builder()
                .id(m.getId().toString())
                .title(m.getTitle())
                .description(m.getDescription())
                .durationMinutes(m.getDurationMinutes())
                .genre(m.getGenre())
                .languages(m.getLanguages())
                .releaseDate(m.getReleaseDate())
                .endDate(m.getEndDate())
                .director(m.getDirector())
                .castMembers(m.getCastMembers())
                .posterUrl(m.getPosterUrl())
                .trailerUrl(m.getTrailerUrl())
                .rating(m.getRating())
                .isActive(m.getIsActive())
                .build();
    }

    private TheatreResponse mapToTheatreResponse(Theatre t) {
        return TheatreResponse.builder()
                .id(t.getId().toString())
                .partnerId(t.getPartner().getId().toString())
                .cityName(t.getCity().getName())
                .name(t.getName())
                .address(t.getAddress())
                .latitude(t.getLatitude())
                .longitude(t.getLongitude())
                .contactPhone(t.getContactPhone())
                .totalScreens(t.getTotalScreens())
                .build();
    }

    private ScreenResponse mapToScreenResponse(Screen s) {
        return ScreenResponse.builder()
                .id(s.getId().toString())
                .theatreId(s.getTheatre().getId().toString())
                .name(s.getName())
                .totalSeats(s.getTotalSeats())
                .screenType(s.getScreenType().name())
                .hasDolbyAtmos(s.getHasDolbyAtmos())
                .hasImax(s.getHasImax())
                .has3d(s.getHas3d())
                .build();
    }

    private ShowResponse mapToShowResponse(Show s) {
        return ShowResponse.builder()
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
                .build();
    }

    private BookingResponse mapToBookingResponse(Booking b) {
        return BookingResponse.builder()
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
                .build();
    }
}
