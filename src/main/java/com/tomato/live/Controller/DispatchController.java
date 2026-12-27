
package com.tomato.live.Controller;

import com.tomato.live.entity.Order;
import com.tomato.live.service.DispatchService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/{orderId}/accept")
    public Order acceptOffer(
            @PathVariable Long orderId,
            Authentication authentication) {

        return dispatchService.acceptOffer(
                orderId,
                authentication.getName()
        );
    }

    @PostMapping("/{orderId}/reject")
    public Order rejectOffer(
            @PathVariable Long orderId,
            Authentication authentication) {

        return dispatchService.rejectOffer(
                orderId,
                authentication.getName()
        );
    }
}
