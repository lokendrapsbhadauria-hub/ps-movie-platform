package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
public class SeatResponse {
    private String id;
    private String rowLabel;
    private Integer seatNumber;
    private String seatType;
    private BigDecimal price;
    private Boolean isAvailable;
}
