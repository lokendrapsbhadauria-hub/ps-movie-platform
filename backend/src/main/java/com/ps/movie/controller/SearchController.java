package com.ps.movie.controller;

import com.ps.movie.dto.ApiResponse;
import com.ps.movie.entity.Movie;
import com.ps.movie.repository.CityRepository;
import com.ps.movie.repository.MovieRepository;
import com.ps.movie.service.LLMService;
import com.ps.movie.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
@Tag(name = "Smart Search", description = "AI-powered natural language movie search")
public class SearchController {

    private final LLMService llmService;
    private final MovieRepository movieRepository;
    private final CityRepository cityRepository;

    @PostMapping
    @Operation(summary = "Smart search with natural language query")
    public ResponseEntity<ApiResponse<Map<String, Object>>> smartSearch(
            @RequestBody Map<String, String> request) {

        String query = request.getOrDefault("query", "");
        Map<String, Object> parsed = llmService.parseSearchQuery(query);

        List<Movie> movies = movieRepository.findByIsActiveTrue();

        String genre = parsed.get("genre") != null ? parsed.get("genre").toString() : null;
        String language = parsed.get("language") != null ? parsed.get("language").toString() : null;
        String title = parsed.get("title") != null ? parsed.get("title").toString() : null;
        String director = parsed.get("director") != null ? parsed.get("director").toString() : null;

        final String fGenre = genre;
        final String fLanguage = language;
        final String fTitle = title;
        final String fDirector = director;

        List<Movie> filtered = movies.stream()
                .filter(m -> fGenre == null || m.getGenre().toLowerCase().contains(fGenre.toLowerCase()))
                .filter(m -> fLanguage == null || m.getLanguages().stream()
                        .anyMatch(l -> l.equalsIgnoreCase(fLanguage)))
                .filter(m -> fTitle == null || m.getTitle().toLowerCase().contains(fTitle.toLowerCase()))
                .filter(m -> fDirector == null || (m.getDirector() != null
                        && m.getDirector().toLowerCase().contains(fDirector.toLowerCase())))
                .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("query", query);
        result.put("parsedParameters", parsed);
        result.put("llmPowered", llmService.isConfigured());
        result.put("resultCount", filtered.size());
        result.put("movies", filtered.stream().map(m -> {
            Map<String, Object> movieMap = new LinkedHashMap<>();
            movieMap.put("id", m.getId().toString());
            movieMap.put("title", m.getTitle());
            movieMap.put("genre", m.getGenre());
            movieMap.put("rating", m.getRating());
            movieMap.put("durationMinutes", m.getDurationMinutes());
            movieMap.put("languages", m.getLanguages());
            movieMap.put("director", m.getDirector());
            movieMap.put("posterUrl", m.getPosterUrl());
            return movieMap;
        }).collect(Collectors.toList()));

        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
