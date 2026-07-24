package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.dto.TheatreRequest;
import com.ps.movie.dto.TheatreResponse;
import com.ps.movie.service.TheatreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/theatres")
@RequiredArgsConstructor
@Tag(name = "Theatres", description = "Theatre management endpoints")
public class TheatreController {

    private final TheatreService theatreService;

    @GetMapping("/city/{cityId}")
    @Operation(summary = "Get theatres by city")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getTheatresByCity(@PathVariable UUID cityId) {
        List<TheatreResponse> theatres = theatreService.getTheatresByCity(cityId);
        return ResponseEntity.ok(ApiResponse.success(theatres));
    }

    @GetMapping("/city/{cityId}/movie/{movieId}")
    @Operation(summary = "Get theatres showing a specific movie in a city")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getTheatresByCityAndMovie(
            @PathVariable UUID cityId,
            @PathVariable UUID movieId) {
        List<TheatreResponse> theatres = theatreService.getTheatresByCityAndMovie(cityId, movieId);
        return ResponseEntity.ok(ApiResponse.success(theatres));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get theatre by ID")
    public ResponseEntity<ApiResponse<TheatreResponse>> getTheatreById(@PathVariable UUID id) {
        TheatreResponse theatre = theatreService.getTheatreById(id);
        return ResponseEntity.ok(ApiResponse.success(theatre));
    }

    @GetMapping("/partner/{partnerId}")
    @Operation(summary = "Get theatres by partner")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getTheatresByPartner(@PathVariable UUID partnerId) {
        List<TheatreResponse> theatres = theatreService.getTheatresByPartner(partnerId);
        return ResponseEntity.ok(ApiResponse.success(theatres));
    }

    @PostMapping("/partner/{partnerId}")
    @Operation(summary = "Create theatre (Partner only)")
    public ResponseEntity<ApiResponse<TheatreResponse>> createTheatre(
            @PathVariable UUID partnerId,
            @Valid @RequestBody TheatreRequest request) {
        TheatreResponse theatre = theatreService.createTheatre(partnerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Theatre created successfully", theatre));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update theatre (Partner only)")
    public ResponseEntity<ApiResponse<TheatreResponse>> updateTheatre(
            @PathVariable UUID id,
            @Valid @RequestBody TheatreRequest request) {
        TheatreResponse theatre = theatreService.updateTheatre(id, request);
        return ResponseEntity.ok(ApiResponse.success("Theatre updated successfully", theatre));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete theatre (Partner only)")
    public ResponseEntity<ApiResponse<Void>> deleteTheatre(@PathVariable UUID id) {
        theatreService.deleteTheatre(id);
        return ResponseEntity.ok(ApiResponse.success("Theatre deleted successfully", null));
    }
}
