package com.ps.movie.repository;

import com.ps.movie.entity.SeatLayout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SeatLayoutRepository extends JpaRepository<SeatLayout, UUID> {
    List<SeatLayout> findByScreenIdAndIsActiveTrue(UUID screenId);
    List<SeatLayout> findByScreenIdAndRowLabelAndIsActiveTrue(UUID screenId, String rowLabel);
}
