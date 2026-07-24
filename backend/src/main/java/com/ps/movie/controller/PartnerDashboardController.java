package com.ps.movie.controller;

import com.ps.movie.dto.*;
import com.ps.movie.service.PartnerDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/partner")
@RequiredArgsConstructor
@Tag(name = "Partner Dashboard", description = "Theatre partner management endpoints")
public class PartnerDashboardController {

    private final PartnerDashboardService partnerDashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get partner dashboard stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(@AuthenticationPrincipal String partnerId) {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats",
                partnerDashboardService.getDashboardStats(UUID.fromString(partnerId))));
    }

    @GetMapping("/theatres")
    @Operation(summary = "Get partner's theatres")
    public ResponseEntity<ApiResponse<List<TheatreResponse>>> getMyTheatres(@AuthenticationPrincipal String partnerId) {
        return ResponseEntity.ok(ApiResponse.success("Theatres fetched",
                partnerDashboardService.getMyTheatres(UUID.fromString(partnerId))));
    }

    @GetMapping("/screens")
    @Operation(summary = "Get partner's screens")
    public ResponseEntity<ApiResponse<List<ScreenResponse>>> getMyScreens(@AuthenticationPrincipal String partnerId) {
        return ResponseEntity.ok(ApiResponse.success("Screens fetched",
                partnerDashboardService.getMyScreens(UUID.fromString(partnerId))));
    }

    @GetMapping("/shows")
    @Operation(summary = "Get partner's shows")
    public ResponseEntity<ApiResponse<List<ShowResponse>>> getMyShows(@AuthenticationPrincipal String partnerId) {
        return ResponseEntity.ok(ApiResponse.success("Shows fetched",
                partnerDashboardService.getMyShows(UUID.fromString(partnerId))));
    }

    @GetMapping("/bookings")
    @Operation(summary = "Get partner's bookings")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings(@AuthenticationPrincipal String partnerId) {
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched",
                partnerDashboardService.getMyBookings(UUID.fromString(partnerId))));
    }
}
