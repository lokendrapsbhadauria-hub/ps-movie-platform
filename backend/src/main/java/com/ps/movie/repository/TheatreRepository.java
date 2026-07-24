package com.ps.movie.repository;

import com.ps.movie.entity.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TheatreRepository extends JpaRepository<Theatre, UUID> {
    List<Theatre> findByPartnerIdAndIsActiveTrue(UUID partnerId);
    List<Theatre> findByCityIdAndIsActiveTrue(UUID cityId);
    List<Theatre> findByPartnerId(UUID partnerId);
    
    @Query("SELECT t FROM Theatre t WHERE t.city.id = :cityId AND t.isActive = true " +
           "AND EXISTS (SELECT m FROM Movie m WHERE m.id = :movieId AND m.isActive = true " +
           "AND EXISTS (SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.screen.theatre.id = t.id AND s.isActive = true))")
    List<Theatre> findTheatresByCityAndMovie(@Param("cityId") UUID cityId, @Param("movieId") UUID movieId);
}
