package com.tomato.live.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "rider_locations")
@Getter
@Setter
@NoArgsConstructor
public class RiderLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long riderId;

    private Double latitude;
    private Double longitude;

    private LocalDateTime lastUpdated;
}