package com.ps.movie.repository;

import com.ps.movie.entity.BookedSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookingSeatRepository extends JpaRepository<BookedSeat, UUID> {
    List<BookedSeat> findByBookingId(UUID bookingId);
}
