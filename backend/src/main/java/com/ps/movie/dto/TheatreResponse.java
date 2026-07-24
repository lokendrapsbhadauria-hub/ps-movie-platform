package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class TheatreResponse {
    private String id;
    private String partnerId;
    private String cityName;
    private String name;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String contactPhone;
    private Integer totalScreens;
    private List<ScreenResponse> screens;
}
