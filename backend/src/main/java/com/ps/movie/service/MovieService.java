package com.ps.movie.service;

import com.ps.movie.dto.MovieRequest;
import com.ps.movie.dto.MovieResponse;
import com.ps.movie.dto.ShowResponse;
import com.ps.movie.entity.Movie;
import com.ps.movie.exception.ResourceNotFoundException;
import com.ps.movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowService showService;

    public Page<MovieResponse> getAllMovies(Pageable pageable) {
        return movieRepository.findAll(pageable)
                .map(this::mapToMovieResponse);
    }

    public List<MovieResponse> getActiveMovies() {
        return movieRepository.findByIsActiveTrue()
                .stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(UUID id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        return mapToMovieResponse(movie);
    }

    public List<MovieResponse> getMoviesByCity(UUID cityId) {
        return movieRepository.findMoviesByCityAndLanguages(cityId, List.of())
                .stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    public List<MovieResponse> getMoviesByCityAndGenre(UUID cityId, String genre) {
        return movieRepository.findMoviesByCityAndGenre(cityId, genre)
                .stream()
                .map(this::mapToMovieResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .genre(request.getGenre())
                .languages(request.getLanguages())
                .releaseDate(request.getReleaseDate())
                .endDate(request.getEndDate())
                .director(request.getDirector())
                .castMembers(request.getCastMembers())
                .posterUrl(request.getPosterUrl())
                .trailerUrl(request.getTrailerUrl())
                .build();

        movie = movieRepository.save(movie);
        return mapToMovieResponse(movie);
    }

    @Transactional
    public MovieResponse updateMovie(UUID id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));

        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setGenre(request.getGenre());
        movie.setLanguages(request.getLanguages());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setEndDate(request.getEndDate());
        movie.setDirector(request.getDirector());
        movie.setCastMembers(request.getCastMembers());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());

        movie = movieRepository.save(movie);
        return mapToMovieResponse(movie);
    }

    @Transactional
    public void deleteMovie(UUID id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        movie.setIsActive(false);
        movieRepository.save(movie);
    }

    private MovieResponse mapToMovieResponse(Movie movie) {
        List<ShowResponse> shows = showService.getShowsByMovieId(movie.getId());

        return MovieResponse.builder()
                .id(movie.getId().toString())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .durationMinutes(movie.getDurationMinutes())
                .genre(movie.getGenre())
                .languages(movie.getLanguages())
                .releaseDate(movie.getReleaseDate())
                .endDate(movie.getEndDate())
                .director(movie.getDirector())
                .castMembers(movie.getCastMembers())
                .posterUrl(movie.getPosterUrl())
                .trailerUrl(movie.getTrailerUrl())
                .rating(movie.getRating())
                .shows(shows)
                .build();
    }
}
