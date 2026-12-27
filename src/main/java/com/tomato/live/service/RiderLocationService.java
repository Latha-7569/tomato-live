
package com.tomato.live.service;

import com.tomato.live.entity.RiderLocation;
import com.tomato.live.repository.RiderLocationRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

@Service
public class RiderLocationService {

    private final RiderLocationRepository locationRepository;
    private final UserRepository userRepository;

    public RiderLocationService(
            RiderLocationRepository locationRepository,
            UserRepository userRepository) {

        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
    }

    // 1. Save or update rider GPS location
    public RiderLocation updateLocation(
            String email,
            Double latitude,
            Double longitude) {

        var rider = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));

        if (!"RIDER".equals(rider.getRole())) {
            throw new RuntimeException(
                    "Only riders can update location");
        }

        if (latitude == null || longitude == null
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            throw new RuntimeException("Invalid GPS coordinates");
        }

        RiderLocation location = locationRepository
                .findByRiderId(rider.getId())
                .orElseGet(RiderLocation::new);

        location.setRiderId(rider.getId());
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setLastUpdated(LocalDateTime.now());

        return locationRepository.save(location);
    }

    // 2. Check whether rider is online
    public boolean isRiderOnline(Long riderId) {

        RiderLocation location = locationRepository
                .findByRiderId(riderId)
                .orElse(null);

        if (location == null || location.getLastUpdated() == null) {
            return false;
        }

        return location.getLastUpdated()
                .isAfter(LocalDateTime.now().minusMinutes(2));
    }

    // 3. Find nearest online rider
    public Optional<RiderLocation> findNearestOnlineRider(
            Double orderLatitude,
            Double orderLongitude) {

        LocalDateTime cutoff =
                LocalDateTime.now().minusMinutes(2);

        return locationRepository.findAll()
                .stream()
                .filter(location -> location.getLastUpdated() != null)
                .filter(location -> location.getLastUpdated()
                        .isAfter(cutoff))
                .filter(location -> location.getLatitude() != null
                        && location.getLongitude() != null)
                .min(Comparator.comparingDouble(location ->
                        calculateDistance(
                                orderLatitude,
                                orderLongitude,
                                location.getLatitude(),
                                location.getLongitude()
                        )
                ));
    }

    // 4. Calculate distance using Haversine formula
    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        final int EARTH_RADIUS = 6371;

        double latDistance =
                Math.toRadians(lat2 - lat1);

        double lonDistance =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2)
                        * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2)
                        * Math.sin(lonDistance / 2);

        double c =
                2 * Math.atan2(
                        Math.sqrt(a),
                        Math.sqrt(1 - a)
                );

        return EARTH_RADIUS * c;
    }
    
}
