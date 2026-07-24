package com.ps.movie.repository;

import com.ps.movie.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface MovieRepository extends JpaRepository<Movie, UUID> {
    List<Movie> findByIsActiveTrue();
    List<Movie> findByGenreAndIsActiveTrue(String genre);
    List<Movie> findByReleaseDateBetweenAndIsActiveTrue(LocalDate start, LocalDate end);
    
    @Query("SELECT DISTINCT m FROM Movie m WHERE m.isActive = true " +
           "AND EXISTS (SELECT l FROM m.languages l WHERE l IN :languages) " +
           "AND EXISTS (SELECT s FROM Show s WHERE s.movie = m AND s.isActive = true " +
           "AND s.screen.theatre.city.id = :cityId)")
    List<Movie> findMoviesByCityAndLanguages(@Param("cityId") UUID cityId, @Param("languages") List<String> languages);
    
    @Query("SELECT DISTINCT m FROM Movie m WHERE m.isActive = true " +
           "AND m.genre = :genre " +
           "AND EXISTS (SELECT s FROM Show s WHERE s.movie = m AND s.isActive = true " +
           "AND s.screen.theatre.city.id = :cityId)")
    List<Movie> findMoviesByCityAndGenre(@Param("cityId") UUID cityId, @Param("genre") String genre);
}
