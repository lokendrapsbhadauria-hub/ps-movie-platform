package com.ps.movie.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingEvent {
    private String eventType;
    private UUID bookingId;
    private String bookingReference;
    private UUID userId;
    private String userEmail;
    private UUID showId;
    private String movieTitle;
    private String theatreName;
    private List<String> seatLabels;
    private BigDecimal totalAmount;
    private BigDecimal finalAmount;
    private String status;
    private LocalDateTime timestamp;
    private String paymentId;
    private String message;
}
