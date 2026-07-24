package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ScreenResponse {
    private String id;
    private String theatreId;
    private String name;
    private Integer totalSeats;
    private String screenType;
    private Boolean hasDolbyAtmos;
    private Boolean hasImax;
    private Boolean has3d;
}
