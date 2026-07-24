package com.ps.movie.repository;

import com.ps.movie.entity.TheatrePartner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TheatrePartnerRepository extends JpaRepository<TheatrePartner, UUID> {
    Optional<TheatrePartner> findByEmail(String email);
    boolean existsByEmail(String email);
}
