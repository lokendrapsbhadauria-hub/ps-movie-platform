package com.ps.movie.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "seat_layouts", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"screen_id", "row_label", "seat_number"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatLayout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(nullable = false)
    private String rowLabel;

    @Column(nullable = false)
    private Integer seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType seatType = SeatType.REGULAR;

    @Column(precision = 3, scale = 2)
    private BigDecimal priceMultiplier = BigDecimal.ONE;

    @Column(nullable = false)
    private Boolean isActive = true;

    public enum SeatType {
        REGULAR, PREMIUM, RECLINER, VIP
    }
}
