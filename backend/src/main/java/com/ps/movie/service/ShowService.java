package com.ps.movie.service;

import com.ps.movie.dto.SeatResponse;
import com.ps.movie.dto.ShowRequest;
import com.ps.movie.dto.ShowResponse;
import com.ps.movie.entity.*;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final SeatLayoutRepository seatLayoutRepository;
    private final BookedSeatRepository bookedSeatRepository;

    public List<ShowResponse> getShowsByMovieId(UUID movieId) {
        return showRepository.findByMovieIdAndIsActiveTrue(movieId)
                .stream()
                .map(this::mapToShowResponse)
                .collect(Collectors.toList());
    }

    public List<ShowResponse> getShowsByMovieCityAndDate(UUID movieId, UUID cityId, LocalDate date) {
        return showRepository.findShowsByMovieCityAndDate(movieId, cityId, date)
                .stream()
                .map(this::mapToShowResponse)
                .collect(Collectors.toList());
    }

    public ShowResponse getShowById(UUID id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
        return mapToShowResponse(show);
    }

    @Transactional
    public ShowResponse createShow(ShowRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        Screen screen = screenRepository.findById(request.getScreenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));

        Show show = Show.builder()
                .movie(movie)
                .screen(screen)
                .showDate(request.getShowDate())
                .showTime(request.getShowTime())
                .language(request.getLanguage())
                .basePrice(request.getBasePrice())
                .build();

        show = showRepository.save(show);
        return mapToShowResponse(show);
    }

    @Transactional
    public void deleteShow(UUID id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found"));
        show.setIsActive(false);
        showRepository.save(show);
    }

    private ShowResponse mapToShowResponse(Show show) {
        List<SeatLayout> allSeats = seatLayoutRepository.findByScreenIdAndIsActiveTrue(show.getScreen().getId());
        List<UUID> bookedSeatIds = bookedSeatRepository.findBookedSeatIdsByShowId(show.getId());

        List<SeatResponse> seatResponses = allSeats.stream()
                .map(seat -> {
                    BigDecimal price = show.getBasePrice().multiply(seat.getPriceMultiplier());
                    boolean isAvailable = !bookedSeatIds.contains(seat.getId());
                    return SeatResponse.builder()
                            .id(seat.getId().toString())
                            .rowLabel(seat.getRowLabel())
                            .seatNumber(seat.getSeatNumber())
                            .seatType(seat.getSeatType().name())
                            .price(price)
                            .isAvailable(isAvailable)
                            .build();
                })
                .collect(Collectors.toList());

        long availableCount = seatResponses.stream().filter(SeatResponse::getIsAvailable).count();

        return ShowResponse.builder()
                .id(show.getId().toString())
                .movieId(show.getMovie().getId().toString())
                .movieTitle(show.getMovie().getTitle())
                .theatreId(show.getScreen().getTheatre().getId().toString())
                .theatreName(show.getScreen().getTheatre().getName())
                .screenName(show.getScreen().getName())
                .showDate(show.getShowDate())
                .showTime(show.getShowTime())
                .language(show.getLanguage())
                .basePrice(show.getBasePrice())
                .availableSeats((int) availableCount)
                .seats(seatResponses)
                .build();
    }
}
