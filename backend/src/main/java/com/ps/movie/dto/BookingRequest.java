package com.ps.movie.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class BookingRequest {

    @NotNull(message = "Show ID is required")
    private UUID showId;

    @NotNull(message = "Seat IDs are required")
    private List<UUID> seatIds;

    private String lockId;

    private String paymentMethod;
}
