package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.dto.ShowRequest;
import com.ps.movie.dto.ShowResponse;
import com.ps.movie.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/shows")
@RequiredArgsConstructor
@Tag(name = "Shows", description = "Show management endpoints")
public class ShowController {

    private final ShowService showService;

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get shows by movie")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShowsByMovie(@PathVariable UUID movieId) {
        List<ShowResponse> shows = showService.getShowsByMovieId(movieId);
        return ResponseEntity.ok(ApiResponse.success(shows));
    }

    @GetMapping("/movie/{movieId}/city/{cityId}")
    @Operation(summary = "Get shows by movie and city")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShowsByMovieAndCity(
            @PathVariable UUID movieId,
            @PathVariable UUID cityId) {
        List<ShowResponse> shows = showService.getShowsByMovieCityAndDate(movieId, cityId, LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success(shows));
    }

    @GetMapping("/movie/{movieId}/city/{cityId}/date/{date}")
    @Operation(summary = "Get shows by movie, city and date")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getShowsByMovieCityAndDate(
            @PathVariable UUID movieId,
            @PathVariable UUID cityId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<ShowResponse> shows = showService.getShowsByMovieCityAndDate(movieId, cityId, date);
        return ResponseEntity.ok(ApiResponse.success(shows));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get show by ID")
    public ResponseEntity<ApiResponse<ShowResponse>> getShowById(@PathVariable UUID id) {
        ShowResponse show = showService.getShowById(id);
        return ResponseEntity.ok(ApiResponse.success(show));
    }

    @PostMapping
    @Operation(summary = "Create show (Partner only)")
    public ResponseEntity<ApiResponse<ShowResponse>> createShow(@Valid @RequestBody ShowRequest request) {
        ShowResponse show = showService.createShow(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Show created successfully", show));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete show (Partner only)")
    public ResponseEntity<ApiResponse<Void>> deleteShow(@PathVariable UUID id) {
        showService.deleteShow(id);
        return ResponseEntity.ok(ApiResponse.success("Show deleted successfully", null));
    }
}
