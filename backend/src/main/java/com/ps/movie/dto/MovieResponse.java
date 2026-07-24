package com.ps.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class MovieResponse {
    private String id;
    private String title;
    private String description;
    private Integer durationMinutes;
    private String genre;
    private List<String> languages;
    private LocalDate releaseDate;
    private LocalDate endDate;
    private String director;
    private List<String> castMembers;
    private String posterUrl;
    private String trailerUrl;
    private Double rating;
    private Boolean isActive;
    private List<ShowResponse> shows;
}
