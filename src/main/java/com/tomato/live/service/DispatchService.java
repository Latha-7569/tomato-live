
package com.tomato.live.service;

import com.tomato.live.dispatch.DispatchQueue;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.DispatchStatus;
import com.tomato.live.entity.RiderLocation;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DispatchService {

    private final OrderRepository orderRepository;
    private final RiderLocationService riderLocationService;
    private final UserRepository userRepository;
    private final DispatchQueue dispatchQueue;

    public DispatchService(
            OrderRepository orderRepository,
            RiderLocationService riderLocationService,
            UserRepository userRepository,
            DispatchQueue dispatchQueue) {

        this.orderRepository = orderRepository;
        this.riderLocationService = riderLocationService;
        this.userRepository = userRepository;
        this.dispatchQueue = dispatchQueue;
    }

    // 1. Find nearest rider and send offer
    @Transactional
    public void dispatchOrder(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getDispatchStatus() != DispatchStatus.PENDING) {
            return;
        }

        Optional<RiderLocation> nearestRider =
                riderLocationService.findNearestOnlineRider(
                        order.getRestaurantLatitude(),
                        order.getRestaurantLongitude()
                );

        if (nearestRider.isEmpty()) {
            System.out.println(
                    "No online riders available for order: " + orderId);
            return;
        }

        RiderLocation rider = nearestRider.get();

        order.setRiderId(rider.getRiderId());
        order.setDispatchStatus(DispatchStatus.OFFERED);

        // Offer expires after 30 seconds
        order.setOfferExpiresAt(
                LocalDateTime.now().plusSeconds(30));

        orderRepository.save(order);

        System.out.println(
                "Rider " + rider.getRiderId()
                        + " offered order " + orderId);
    }

    // 2. Rider accepts an order
    @Transactional
    public Order acceptOffer(Long orderId, String email) {

        var rider = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));
        System.out.println("Logged-in email: " + email);
        System.out.println("User role from database: [" + rider.getRole() + "]");
        if (!"RIDER".equals(rider.getRole())) {
            throw new RuntimeException(
                    "Only riders can accept offers");
        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
        if (order.getDispatchStatus() != DispatchStatus.OFFERED
                || !rider.getId().equals(order.getRiderId())) {
            throw new RuntimeException(
                    "This offer is not assigned to you");
        }

        if (order.getOfferExpiresAt() == null
                || LocalDateTime.now().isAfter(
                order.getOfferExpiresAt())) {
            throw new RuntimeException("Offer has expired");
        }

        order.setDispatchStatus(DispatchStatus.ASSIGNED);
        order.setOfferExpiresAt(null);

        return orderRepository.save(order);
    }

    // 3. Rider rejects an order
    @Transactional
    public Order rejectOffer(Long orderId, String email) {

        var rider = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Rider not found"));
        System.out.println("Logged-in email: " + email);
        System.out.println("User role from database: [" + rider.getRole() + "]");
        if (!"RIDER".equals(rider.getRole())) {
            throw new RuntimeException(
                    "Only riders can reject offers");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getDispatchStatus() != DispatchStatus.OFFERED
                || !rider.getId().equals(order.getRiderId())) {
            throw new RuntimeException(
                    "This offer is not assigned to you");
        }

        order.setRiderId(null);
        order.setDispatchStatus(DispatchStatus.PENDING);
        order.setOfferExpiresAt(null);

        Order savedOrder = orderRepository.save(order);

        dispatchQueue.addOrder(savedOrder.getId());

        return savedOrder;
    }
}
