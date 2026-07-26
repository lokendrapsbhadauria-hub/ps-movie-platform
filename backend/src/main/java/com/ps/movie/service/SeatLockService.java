package com.ps.movie.service;

import com.ps.movie.adapter.PartnerAdapter;
import com.ps.movie.adapter.PartnerAdapterFactory;
import com.ps.movie.dto.*;
import com.ps.movie.entity.*;
import com.ps.movie.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatLockService {

    private final PartnerAdapterFactory adapterFactory;
    private final ShowRepository showRepository;
    private final TheatreRepository theatreRepository;
    private final StringRedisTemplate redisTemplate;

    private static final String LOCK_PREFIX = "seat:lock:";
    private static final int DEFAULT_LOCK_TTL_MINUTES = 5;

    public PartnerAdapter.LockSeatsResponse lockSeats(UUID showId, UUID userId, List<String> seatIds) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        PartnerAdapter adapter = getAdapterForShow(show);

        PartnerAdapter.LockSeatsRequest request = new PartnerAdapter.LockSeatsRequest(
                showId, userId, seatIds, DEFAULT_LOCK_TTL_MINUTES);

        return adapter.lockSeats(request);
    }

    public PartnerAdapter.ReleaseSeatsResponse releaseSeats(String lockId, UUID showId, List<String> seatIds) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        PartnerAdapter adapter = getAdapterForShow(show);

        PartnerAdapter.ReleaseSeatsRequest request = new PartnerAdapter.ReleaseSeatsRequest(lockId, showId, seatIds);
        return adapter.releaseSeats(request);
    }

    public boolean validateLock(UUID showId, String lockId, List<String> seatIds) {
        String showKey = LOCK_PREFIX + showId;
        for (String seatId : seatIds) {
            String lockKey = showKey + ":" + seatId;
            String currentLock = redisTemplate.opsForValue().get(lockKey);
            if (!lockId.equals(currentLock)) {
                return false;
            }
        }
        return true;
    }

    public Map<String, Object> getSeatAvailability(UUID showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        PartnerAdapter adapter = getAdapterForShow(show);
        return adapter.getSeatLayout(showId);
    }

    public Map<String, Object> getLockedSeats(UUID showId) {
        String showKey = LOCK_PREFIX + showId;
        Set<String> keys = redisTemplate.keys(showKey + ":*");
        if (keys == null) return Map.of("lockedSeats", List.of());

        List<String> lockedSeatIds = keys.stream()
                .map(key -> key.substring(key.lastIndexOf(':') + 1))
                .collect(Collectors.toList());

        return Map.of("lockedSeats", lockedSeatIds, "count", lockedSeatIds.size());
    }

    private PartnerAdapter getAdapterForShow(Show show) {
        Theatre theatre = show.getScreen().getTheatre();
        String integrationType = theatre.getIntegrationType();
        if (integrationType == null || integrationType.isBlank()) {
            integrationType = "MANAGED";
        }
        return adapterFactory.getAdapter(integrationType);
    }

    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredLocks() {
        log.debug("Running seat lock cleanup...");
        // Redis TTL handles this automatically, but we can clean up any DB artifacts
    }
}
