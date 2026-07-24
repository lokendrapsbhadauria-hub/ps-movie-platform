package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.dto.MovieRequest;
import com.ps.movie.dto.MovieResponse;
import com.ps.movie.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    @Operation(summary = "Get all movies with pagination")
    public ResponseEntity<ApiResponse<Page<MovieResponse>>> getAllMovies(Pageable pageable) {
        Page<MovieResponse> movies = movieService.getAllMovies(pageable);
        return ResponseEntity.ok(ApiResponse.success(movies));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active movies")
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getActiveMovies() {
        List<MovieResponse> movies = movieService.getActiveMovies();
        return ResponseEntity.ok(ApiResponse.success(movies));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID")
    public ResponseEntity<ApiResponse<MovieResponse>> getMovieById(@PathVariable UUID id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(ApiResponse.success(movie));
    }

    @GetMapping("/city/{cityId}")
    @Operation(summary = "Get movies by city")
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getMoviesByCity(@PathVariable UUID cityId) {
        List<MovieResponse> movies = movieService.getMoviesByCity(cityId);
        return ResponseEntity.ok(ApiResponse.success(movies));
    }

    @GetMapping("/city/{cityId}/genre/{genre}")
    @Operation(summary = "Get movies by city and genre")
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getMoviesByCityAndGenre(
            @PathVariable UUID cityId,
            @PathVariable String genre) {
        List<MovieResponse> movies = movieService.getMoviesByCityAndGenre(cityId, genre);
        return ResponseEntity.ok(ApiResponse.success(movies));
    }

    @PostMapping
    @Operation(summary = "Create a new movie (Admin)")
    public ResponseEntity<ApiResponse<MovieResponse>> createMovie(@Valid @RequestBody MovieRequest request) {
        MovieResponse movie = movieService.createMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Movie created successfully", movie));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update movie (Admin)")
    public ResponseEntity<ApiResponse<MovieResponse>> updateMovie(
            @PathVariable UUID id,
            @Valid @RequestBody MovieRequest request) {
        MovieResponse movie = movieService.updateMovie(id, request);
        return ResponseEntity.ok(ApiResponse.success("Movie updated successfully", movie));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete movie (Admin)")
    public ResponseEntity<ApiResponse<Void>> deleteMovie(@PathVariable UUID id) {
        movieService.deleteMovie(id);
        return ResponseEntity.ok(ApiResponse.success("Movie deleted successfully", null));
    }
}
