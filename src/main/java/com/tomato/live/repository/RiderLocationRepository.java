package com.tomato.live.repository;

import com.tomato.live.entity.RiderLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RiderLocationRepository
        extends JpaRepository<RiderLocation, Long> {

    Optional<RiderLocation> findByRiderId(Long riderId);
}
