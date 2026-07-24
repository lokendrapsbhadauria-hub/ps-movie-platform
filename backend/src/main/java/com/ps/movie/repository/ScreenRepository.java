package com.ps.movie.repository;

import com.ps.movie.entity.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ScreenRepository extends JpaRepository<Screen, UUID> {
    List<Screen> findByTheatreIdAndIsActiveTrue(UUID theatreId);
    List<Screen> findByTheatreIdIn(List<UUID> theatreIds);
}
