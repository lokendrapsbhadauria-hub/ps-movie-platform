package com.ps.movie.controller;

import com.ps.movie.dto.*;
import com.ps.movie.entity.User;
import com.ps.movie.repository.UserRepository;
import com.ps.movie.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin management endpoints")
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats", adminService.getDashboardStats()));
    }

    // ── Movies ──────────────────────────────────────────────────

    @GetMapping("/movies")
    @Operation(summary = "Get all movies")
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getAllMovies() {
        return ResponseEntity.ok(ApiResponse.success("Movies fetched", adminService.getAllMovies()));
    }

    @PostMapping("/movies")
    @Operation(summary = "Create a movie")
    public ResponseEntity<ApiResponse<MovieResponse>> createMovie(@RequestBody MovieRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Movie created", adminService.createMovie(request)));
    }

    @PutMapping("/movies/{id}")
    @Operation(summary = "Update a movie")
    public ResponseEntity<ApiResponse<MovieResponse>> updateMovie(@PathVariable UUID id, @RequestBody MovieRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Movie updated", adminService.updateMovie(id, request)));
    }

    @DeleteMapping("/movies/{id}")
    @Operation(summary = "Delete (soft) a movie")
    public ResponseEntity<ApiResponse<Void>> deleteMovie(@PathVariable UUID id) {
        adminService.deleteMovie(id);
        return ResponseEntity.ok(ApiResponse.success("Movie deleted", null));
    }

    // ── Theatres ────────────────────────────────────────────────

    @GetMapping("/theatres")
    @Operation(summary = "Get all theatres")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getAllTheatres() {
        return ResponseEntity.ok(ApiResponse.success("Theatres fetched", adminService.getAllTheatres()));
    }

    // ── Screens ─────────────────────────────────────────────────

    @GetMapping("/screens")
    @Operation(summary = "Get all screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getAllScreens() {
        return ResponseEntity.ok(ApiResponse.success("Screens fetched", adminService.getAllScreens()));
    }

    // ── Shows ───────────────────────────────────────────────────

    @GetMapping("/shows")
    @Operation(summary = "Get all shows")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getAllShows() {
        return ResponseEntity.ok(ApiResponse.success("Shows fetched", adminService.getAllShows()));
    }

    // ── Partners ────────────────────────────────────────────────

    @GetMapping("/partners")
    @Operation(summary = "Get all theatre partners")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllPartners() {
        return ResponseEntity.ok(ApiResponse.success("Partners fetched", adminService.getAllPartners()));
    }

    @PostMapping("/partners")
    @Operation(summary = "Create a theatre partner")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPartner(@RequestBody PartnerRegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Partner created", adminService.createPartner(request)));
    }

    @PutMapping("/partners/{id}/verify")
    @Operation(summary = "Verify a theatre partner")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyPartner(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Partner verified", adminService.verifyPartner(id)));
    }

    // ── Bookings ────────────────────────────────────────────────

    @GetMapping("/bookings")
    @Operation(summary = "Get all bookings")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched", adminService.getAllBookings()));
    }

    @GetMapping("/whoami")
    @Operation(summary = "Check admin identity")
    public ResponseEntity<ApiResponse<Map<String, Object>>> whoami(@AuthenticationPrincipal String userId) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("userId", userId);
        info.put("principalType", userId != null ? userId.getClass().getSimpleName() : "null");
        return ResponseEntity.ok(ApiResponse.success("Admin info", info));
    }
}
