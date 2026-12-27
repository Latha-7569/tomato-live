package com.tomato.live.Controller;

import com.tomato.live.dto.LocationRequest;
import com.tomato.live.entity.RiderLocation;
import com.tomato.live.service.RiderLocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rider/location")
public class RiderLocationController {

    private final RiderLocationService locationService;

    public RiderLocationController(RiderLocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping
    public ResponseEntity<RiderLocation> updateLocation(
            @RequestBody LocationRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                locationService.updateLocation(
                        authentication.getName(),
                        request.getLatitude(),
                        request.getLongitude()
                )
        );
    }
    @GetMapping("/status/{riderId}")
    public ResponseEntity<String> getRiderStatus(
            @PathVariable Long riderId) {

        boolean online = locationService.isRiderOnline(riderId);

        if (online) {
            return ResponseEntity.ok("Rider is ONLINE");
        }

        return ResponseEntity.ok("Rider is OFFLINE");
    }
    @GetMapping("/nearest")
    public ResponseEntity<?> findNearestRider(
            @RequestParam Double latitude,
            @RequestParam Double longitude) {

        return locationService.findNearestOnlineRider(latitude, longitude)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity
                        .status(404)
                        .body("No online riders found"));
    }
}