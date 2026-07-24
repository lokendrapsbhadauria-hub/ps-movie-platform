package com.ps.movie.repository;

import com.ps.movie.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShowRepository extends JpaRepository<Show, UUID> {
    List<Show> findByMovieIdAndIsActiveTrue(UUID movieId);
    List<Show> findByScreenIdAndShowDateAndIsActiveTrue(UUID screenId, LocalDate showDate);
    
    @Query("SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.isActive = true " +
           "AND s.screen.theatre.city.id = :cityId AND s.showDate = :showDate")
    List<Show> findShowsByMovieCityAndDate(@Param("movieId") UUID movieId, 
                                          @Param("cityId") UUID cityId, 
                                          @Param("showDate") LocalDate showDate);
    
    @Query("SELECT s FROM Show s WHERE s.screen.theatre.partner.id = :partnerId AND s.isActive = true " +
           "AND s.showDate BETWEEN :startDate AND :endDate")
    List<Show> findShowsByPartnerAndDateRange(@Param("partnerId") UUID partnerId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);
    List<Show> findByScreenTheatreIdIn(List<UUID> theatreIds);
}
