package com.ps.movie.adapter.impl;

import com.ps.movie.adapter.PartnerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;

@Slf4j
@Component
public class ExternalPartnerAdapter implements PartnerAdapter {

    private final RestTemplate restTemplate;

    public ExternalPartnerAdapter() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public String getPartnerType() {
        return "EXTERNAL";
    }

    @Override
    public LockSeatsResponse lockSeats(LockSeatsRequest request) {
        log.info("External adapter: lockSeats for show {} seats {}", request.showId(), request.seatIds());
        return new LockSeatsResponse(false, null, List.of(),
                "External partner adapter not yet configured. Contact partner to set up API integration.");
    }

    @Override
    public ReleaseSeatsResponse releaseSeats(ReleaseSeatsRequest request) {
        log.info("External adapter: releaseSeats lock {}", request.lockId());
        return new ReleaseSeatsResponse(true, "Release requested");
    }

    @Override
    public ConfirmBookingResponse confirmBooking(ConfirmBookingRequest request) {
        log.info("External adapter: confirmBooking {}", request.lockId());
        return new ConfirmBookingResponse(false, null, null,
                "External partner adapter not yet configured");
    }

    @Override
    public CancelBookingResponse cancelBooking(CancelBookingRequest request) {
        log.info("External adapter: cancelBooking {}", request.bookingReference());
        return new CancelBookingResponse(false, "External partner adapter not yet configured");
    }

    @Override
    public List<Map<String, Object>> getShows(UUID movieId, UUID cityId, String date) {
        return List.of();
    }

    @Override
    public Map<String, Object> getSeatLayout(UUID showId) {
        return Map.of("error", "External adapter not configured");
    }

    @Override
    public Map<String, Object> getBooking(String bookingId) {
        return Map.of("error", "External adapter not configured");
    }

    @Override
    public boolean isHealthy() {
        return false;
    }
}
