package com.ps.movie.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class MovieRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    @NotBlank(message = "Genre is required")
    private String genre;

    @NotEmpty(message = "At least one language is required")
    private List<String> languages;

    @NotNull(message = "Release date is required")
    @FutureOrPresent(message = "Release date cannot be in the past")
    private LocalDate releaseDate;

    private LocalDate endDate;

    private String director;

    private List<String> castMembers;

    private String posterUrl;

    private String trailerUrl;

    private Double rating;
}
