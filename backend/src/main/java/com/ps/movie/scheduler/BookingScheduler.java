package com.ps.movie.scheduler;

import com.ps.movie.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingScheduler {

    private final BookingService bookingService;

    @Scheduled(fixedRate = 60000)
    public void expirePendingBookings() {
        log.info("Running scheduled task: expire pending bookings");
        try {
            bookingService.expirePendingBookings();
            log.info("Successfully expired pending bookings");
        } catch (Exception e) {
            log.error("Error expiring pending bookings: {}", e.getMessage());
        }
    }
}
