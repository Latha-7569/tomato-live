package com.tomato.live.Controller;
import org.springframework.security.core.Authentication;
import com.tomato.live.entity.Order;
import com.tomato.live.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.tomato.live.dto.OrderStatusRequest;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody Order order,
            Authentication authentication) {

        Order createdOrder = orderService.createOrder(
                order,
                idempotencyKey,
                authentication.getName()
        );

        return ResponseEntity.ok(createdOrder);
    }
  
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody OrderStatusRequest request,
            Authentication authentication) {

        Order updatedOrder = orderService.updateOrderStatus(
                orderId,
                request.getStatus(),
                authentication
        );

        return ResponseEntity.ok(updatedOrder);
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(
            @PathVariable Long orderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.getOrderByIdForCustomer(
                        orderId, authentication.getName()
                )
        );
    }
    }
