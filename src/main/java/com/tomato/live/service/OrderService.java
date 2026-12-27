
package com.tomato.live.service;

import com.tomato.live.dispatch.DispatchQueue;
import com.tomato.live.entity.DispatchStatus;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.OrderStatus;
import com.tomato.live.entity.User;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DispatchQueue dispatchQueue;

    // Constructor injection
    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            DispatchQueue dispatchQueue) {

        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.dispatchQueue = dispatchQueue;
    }

    // 1. Create order
    public Order createOrder(
            Order order,
            String idempotencyKey,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new RuntimeException("Idempotency key is required");
        }

        // Check duplicate order request
        var existingOrder =
                orderRepository.findByIdempotencyKey(idempotencyKey);

        if (existingOrder.isPresent()) {

            if (!existingOrder.get().getCustomerId().equals(user.getId())) {
                throw new RuntimeException("Invalid idempotency key");
            }

            return existingOrder.get();
        }

        // Set order details
        order.setCustomerId(user.getId());
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.PLACED);
        order.setDispatchStatus(DispatchStatus.PENDING);
        order.setPaymentStatus("PENDING");

        // Save order in database
        Order savedOrder = orderRepository.save(order);

        // Add saved order ID to dispatch queue
        dispatchQueue.addOrder(savedOrder.getId());

        return savedOrder;
    }

    // 2. Update order status
    public Order updateOrderStatus(
            Long orderId,
            OrderStatus newStatus,
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        if (newStatus == OrderStatus.CONFIRMED
                || newStatus == OrderStatus.PREPARING
                || newStatus == OrderStatus.READY) {

            if (!role.equals("ROLE_RESTAURANT")) {
                throw new RuntimeException(
                        "Only restaurant can update this status");
            }

        } else if (newStatus == OrderStatus.PICKED_UP
                || newStatus == OrderStatus.DELIVERED) {

            if (!role.equals("ROLE_RIDER")) {
                throw new RuntimeException(
                        "Only rider can update this status");
            }

        } else {
            throw new RuntimeException("Invalid status update");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        OrderStatus currentStatus = order.getStatus();

        // Validate order status transition
        if ((currentStatus == OrderStatus.PLACED
                && newStatus == OrderStatus.CONFIRMED)
                || (currentStatus == OrderStatus.CONFIRMED
                && newStatus == OrderStatus.PREPARING)
                || (currentStatus == OrderStatus.PREPARING
                && newStatus == OrderStatus.READY)
                || (currentStatus == OrderStatus.READY
                && newStatus == OrderStatus.PICKED_UP)
                || (currentStatus == OrderStatus.PICKED_UP
                && newStatus == OrderStatus.DELIVERED)) {

            order.setStatus(newStatus);
            return orderRepository.save(order);

        } else {
            throw new RuntimeException(
                    "Invalid order status transition: "
                            + currentStatus + " to " + newStatus);
        }
    }

    // 3. Get order by ID
    public Order getOrderById(Long orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
    }

    // 4. Get order only if it belongs to the customer
    public Order getOrderByIdForCustomer(
            Long orderId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (!order.getCustomerId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not allowed to view this order");
        }

        return order;
    }
}
