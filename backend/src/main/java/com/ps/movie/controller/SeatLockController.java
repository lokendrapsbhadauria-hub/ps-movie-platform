package com.ps.movie.controller;

import com.ps.movie.adapter.PartnerAdapter;
import com.ps.movie.dto.ApiResponse;
import com.ps.movie.entity.User;
import com.ps.movie.repository.UserRepository;
import com.ps.movie.service.SeatLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/locks")
@RequiredArgsConstructor
@Tag(name = "Seat Locking", description = "Seat lock/unlock/confirm endpoints")
public class SeatLockController {

    private final SeatLockService seatLockService;
    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Lock seats for a show (5 min TTL)")
    public ResponseEntity<ApiResponse<PartnerAdapter.LockSeatsResponse>> lockSeats(
            @AuthenticationPrincipal String userId,
            @RequestBody Map<String, Object> body) {

        UUID showId = UUID.fromString((String) body.get("showId"));
        @SuppressWarnings("unchecked")
        List<String> seatIds = (List<String>) body.get("seatIds");

        PartnerAdapter.LockSeatsResponse response =
                seatLockService.lockSeats(showId, UUID.fromString(userId), seatIds);

        return ResponseEntity.ok(ApiResponse.success(response.message(), response));
    }

    @DeleteMapping
    @Operation(summary = "Release locked seats")
    public ResponseEntity<ApiResponse<PartnerAdapter.ReleaseSeatsResponse>> releaseSeats(
            @RequestBody Map<String, Object> body) {

        String lockId = (String) body.get("lockId");
        UUID showId = UUID.fromString((String) body.get("showId"));
        @SuppressWarnings("unchecked")
        List<String> seatIds = (List<String>) body.get("seatIds");

        PartnerAdapter.ReleaseSeatsResponse response =
                seatLockService.releaseSeats(lockId, showId, seatIds);

        return ResponseEntity.ok(ApiResponse.success(response.message(), response));
    }

    @GetMapping("/show/{showId}")
    @Operation(summary = "Get seat availability for a show")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAvailability(@PathVariable UUID showId) {
        Map<String, Object> availability = seatLockService.getSeatAvailability(showId);
        return ResponseEntity.ok(ApiResponse.success("Seat availability", availability));
    }

    @GetMapping("/show/{showId}/locked")
    @Operation(summary = "Get currently locked seats for a show")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLockedSeats(@PathVariable UUID showId) {
        Map<String, Object> locked = seatLockService.getLockedSeats(showId);
        return ResponseEntity.ok(ApiResponse.success("Locked seats", locked));
    }

    @GetMapping("/health")
    @Operation(summary = "Seat lock service health check")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("status", "UP");
        info.put("service", "SeatLockService");
        info.put("lockTtlMinutes", 5);
        return ResponseEntity.ok(ApiResponse.success("Healthy", info));
    }
}
