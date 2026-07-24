package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class BookingResponse {
    private String id;
    private String bookingReference;
    private String movieTitle;
    private String theatreName;
    private String screenName;
    private LocalDateTime showDateTime;
    private String language;
    private List<SeatResponse> seats;
    private BigDecimal totalAmount;
    private BigDecimal convenienceFee;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private String status;
    private LocalDateTime bookedAt;
    private LocalDateTime expiresAt;
}
