package com.ps.movie.service;

import com.ps.movie.dto.ScreenRequest;
import com.ps.movie.dto.ScreenResponse;
import com.ps.movie.entity.Screen;
import com.ps.movie.entity.SeatLayout;
import com.ps.movie.entity.Theatre;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.ScreenRepository;
import com.ps.movie.repository.SeatLayoutRepository;
import com.ps.movie.repository.TheatreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final SeatLayoutRepository seatLayoutRepository;

    public List<ScreenResponse> getScreensByTheatre(UUID theatreId) {
        return screenRepository.findByTheatreIdAndIsActiveTrue(theatreId)
                .stream()
                .map(this::mapToScreenResponse)
                .collect(Collectors.toList());
    }

    public ScreenResponse getScreenById(UUID id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        return mapToScreenResponse(screen);
    }

    @Transactional
    public ScreenResponse createScreen(UUID theatreId, ScreenRequest request) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResourceNotFoundException("Theatre not found"));

        Screen screen = Screen.builder()
                .theatre(theatre)
                .name(request.getName())
                .totalSeats(request.getTotalSeats())
                .screenType(Screen.ScreenType.valueOf(
                        request.getScreenType() != null ? request.getScreenType() : "STANDARD"))
                .hasDolbyAtmos(request.getHasDolbyAtmos() != null ? request.getHasDolbyAtmos() : false)
                .hasImax(request.getHasImax() != null ? request.getHasImax() : false)
                .has3d(request.getHas3d() != null ? request.getHas3d() : false)
                .build();

        screen = screenRepository.save(screen);
        generateSeatLayout(screen, request.getTotalSeats());
        return mapToScreenResponse(screen);
    }

    @Transactional
    public ScreenResponse updateScreen(UUID id, ScreenRequest request) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));

        screen.setName(request.getName());
        screen.setScreenType(Screen.ScreenType.valueOf(
                request.getScreenType() != null ? request.getScreenType() : "STANDARD"));
        screen.setHasDolbyAtmos(request.getHasDolbyAtmos() != null ? request.getHasDolbyAtmos() : false);
        screen.setHasImax(request.getHasImax() != null ? request.getHasImax() : false);
        screen.setHas3d(request.getHas3d() != null ? request.getHas3d() : false);

        screen = screenRepository.save(screen);
        return mapToScreenResponse(screen);
    }

    @Transactional
    public void deleteScreen(UUID id) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found"));
        screen.setIsActive(false);
        screenRepository.save(screen);
    }

    private void generateSeatLayout(Screen screen, int totalSeats) {
        List<SeatLayout> seats = new ArrayList<>();

        int rows = (int) Math.ceil(totalSeats / 10.0);
        int seatsPerRow = 10;

        String[] rowLabels = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"};

        int seatCount = 0;
        for (int i = 0; i < rows && seatCount < totalSeats; i++) {
            String rowLabel = rowLabels[i];
            int currentRowSeats = Math.min(seatsPerRow, totalSeats - seatCount);

            for (int j = 1; j <= currentRowSeats; j++) {
                SeatLayout.SeatType seatType;
                BigDecimal priceMultiplier;

                if (i < 2) {
                    seatType = SeatLayout.SeatType.PREMIUM;
                    priceMultiplier = new BigDecimal("1.5");
                } else if (i >= rows - 2) {
                    seatType = SeatLayout.SeatType.RECLINER;
                    priceMultiplier = new BigDecimal("2.0");
                } else {
                    seatType = SeatLayout.SeatType.REGULAR;
                    priceMultiplier = BigDecimal.ONE;
                }

                SeatLayout seat = SeatLayout.builder()
                        .screen(screen)
                        .rowLabel(rowLabel)
                        .seatNumber(j)
                        .seatType(seatType)
                        .priceMultiplier(priceMultiplier)
                        .build();

                seats.add(seat);
                seatCount++;
            }
        }

        seatLayoutRepository.saveAll(seats);
    }

    private ScreenResponse mapToScreenResponse(Screen screen) {
        return ScreenResponse.builder()
                .id(screen.getId().toString())
                .theatreId(screen.getTheatre().getId().toString())
                .name(screen.getName())
                .totalSeats(screen.getTotalSeats())
                .screenType(screen.getScreenType().name())
                .hasDolbyAtmos(screen.getHasDolbyAtmos())
                .hasImax(screen.getHasImax())
                .has3d(screen.getHas3d())
                .build();
    }
}
