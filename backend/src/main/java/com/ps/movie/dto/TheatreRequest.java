package com.ps.movie.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class TheatreRequest {

    @NotBlank(message = "Theatre name is required")
    private String name;

    @NotNull(message = "City ID is required")
    private UUID cityId;

    @NotBlank(message = "Address is required")
    private String address;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String contactPhone;

    @NotNull(message = "Total screens is required")
    @Min(value = 1, message = "At least one screen is required")
    private Integer totalScreens;
}
