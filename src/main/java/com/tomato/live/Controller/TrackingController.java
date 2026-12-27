
package com.tomato.live.Controller;

import com.tomato.live.dto.TrackingResponse;
import com.tomato.live.service.TrackingService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<TrackingResponse> trackOrder(
            @PathVariable Long orderId,
            Authentication authentication) {

        TrackingResponse response = trackingService.trackOrder(
                orderId,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }
}
