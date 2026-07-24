package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ShowResponse {
    private String id;
    private String movieId;
    private String movieTitle;
    private String theatreId;
    private String theatreName;
    private String screenName;
    private LocalDate showDate;
    private LocalTime showTime;
    private String language;
    private BigDecimal basePrice;
    private Integer availableSeats;
    private List<SeatResponse> seats;
}
