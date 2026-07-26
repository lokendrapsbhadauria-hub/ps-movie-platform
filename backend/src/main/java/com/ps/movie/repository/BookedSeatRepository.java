package com.ps.movie.repository;

import com.ps.movie.entity.BookedSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookedSeatRepository extends JpaRepository<BookedSeat, UUID> {
    
    @Query("SELECT bs.seat.id FROM BookedSeat bs WHERE bs.booking.show.id = :showId " +
           "AND bs.status IN ('RESERVED', 'CONFIRMED')")
    List<UUID> findBookedSeatIdsByShowId(@Param("showId") UUID showId);
    
    List<BookedSeat> findByBookingId(UUID bookingId);

    @Query("SELECT bs FROM BookedSeat bs WHERE bs.booking.show.id = :showId")
    List<BookedSeat> findByShowId(@Param("showId") UUID showId);
}
