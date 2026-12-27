
package com.tomato.live.Controller;

import com.tomato.live.entity.Order;
import com.tomato.live.service.DispatchService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rider/offers")
public class RiderOfferController {

    private final DispatchService dispatchService;

    public RiderOfferController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    // Accept offer
    @PostMapping("/{orderId}/accept")
    public ResponseEntity<Order> acceptOffer(
            @PathVariable Long orderId,
            Authentication authentication) {

        Order order = dispatchService.acceptOffer(
                orderId,
                authentication.getName()
        );

        return ResponseEntity.ok(order);
    }

    // Reject offer
    @PostMapping("/{orderId}/reject")
    public ResponseEntity<Order> rejectOffer(
            @PathVariable Long orderId,
            Authentication authentication) {

        Order order = dispatchService.rejectOffer(
                orderId,
                authentication.getName()
        );

        return ResponseEntity.ok(order);
    }
}
