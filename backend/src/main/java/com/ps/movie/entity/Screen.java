package com.ps.movie.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "screens")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theatre_id", nullable = false)
    private Theatre theatre;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer totalSeats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreenType screenType = ScreenType.STANDARD;

    private Boolean hasDolbyAtmos = false;

    private Boolean hasImax = false;

    private Boolean has3d = false;

    @Column(nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "screen", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SeatLayout> seatLayouts;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ScreenType {
        STANDARD, IMAX, DOLBY, PREMIUM
    }
}
