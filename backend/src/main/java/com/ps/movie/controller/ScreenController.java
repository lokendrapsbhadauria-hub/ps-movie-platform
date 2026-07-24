package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.dto.ScreenRequest;
import com.ps.movie.dto.ScreenResponse;
import com.ps.movie.service.ScreenService;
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
@RequestMapping("/screens")
@RequiredArgsConstructor
@Tag(name = "Screens", description = "Screen management endpoints")
public class ScreenController {

    private final ScreenService screenService;

    @GetMapping("/theatre/{theatreId}")
    @Operation(summary = "Get screens by theatre")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getScreensByTheatre(@PathVariable UUID theatreId) {
        List<ScreenResponse> screens = screenService.getScreensByTheatre(theatreId);
        return ResponseEntity.ok(ApiResponse.success(screens));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get screen by ID")
    public ResponseEntity<ApiResponse<ScreenResponse>> getScreenById(@PathVariable UUID id) {
        ScreenResponse screen = screenService.getScreenById(id);
        return ResponseEntity.ok(ApiResponse.success(screen));
    }

    @PostMapping("/theatre/{theatreId}")
    @Operation(summary = "Create screen (Partner only)")
    public ResponseEntity<ApiResponse<ScreenResponse>> createScreen(
            @PathVariable UUID theatreId,
            @Valid @RequestBody ScreenRequest request) {
        ScreenResponse screen = screenService.createScreen(theatreId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Screen created successfully", screen));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update screen (Partner only)")
    public ResponseEntity<ApiResponse<ScreenResponse>> updateScreen(
            @PathVariable UUID id,
            @Valid @RequestBody ScreenRequest request) {
        ScreenResponse screen = screenService.updateScreen(id, request);
        return ResponseEntity.ok(ApiResponse.success("Screen updated successfully", screen));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete screen (Partner only)")
    public ResponseEntity<ApiResponse<Void>> deleteScreen(@PathVariable UUID id) {
        screenService.deleteScreen(id);
        return ResponseEntity.ok(ApiResponse.success("Screen deleted successfully", null));
    }
}
