package com.ps.movie.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ScreenRequest {

    @NotBlank(message = "Screen name is required")
    private String name;

    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "At least one seat is required")
    private Integer totalSeats;

    private String screenType;

    private Boolean hasDolbyAtmos;

    private Boolean hasImax;

    private Boolean has3d;
}
