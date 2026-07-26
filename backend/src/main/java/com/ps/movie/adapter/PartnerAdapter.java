package com.ps.movie.adapter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface PartnerAdapter {

    String getPartnerType();

    LockSeatsResponse lockSeats(LockSeatsRequest request);

    ReleaseSeatsResponse releaseSeats(ReleaseSeatsRequest request);

    ConfirmBookingResponse confirmBooking(ConfirmBookingRequest request);

    CancelBookingResponse cancelBooking(CancelBookingRequest request);

    List<Map<String, Object>> getShows(UUID movieId, UUID cityId, String date);

    Map<String, Object> getSeatLayout(UUID showId);

    Map<String, Object> getBooking(String bookingId);

    boolean isHealthy();

    // ── Inner DTOs ──────────────────────────────────────────────

    record LockSeatsRequest(
        UUID showId,
        UUID userId,
        List<String> seatIds,
        int lockTtlMinutes
    ) {}

    record LockSeatsResponse(
        boolean success,
        String lockId,
        List<String> lockedSeatIds,
        String message
    ) {}

    record ReleaseSeatsRequest(
        String lockId,
        UUID showId,
        List<String> seatIds
    ) {}

    record ReleaseSeatsResponse(
        boolean success,
        String message
    ) {}

    record ConfirmBookingRequest(
        String lockId,
        UUID showId,
        UUID userId,
        List<String> seatIds,
        String paymentId,
        String paymentMethod
    ) {}

    record ConfirmBookingResponse(
        boolean success,
        String bookingReference,
        String ticketUrl,
        String message
    ) {}

    record CancelBookingRequest(
        String bookingReference,
        String reason
    ) {}

    record CancelBookingResponse(
        boolean success,
        String message
    ) {}
}
