
package com.tomato.live.service;
import com.tomato.live.repository.UserRepository;
import com.tomato.live.dto.TrackingResponse;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.RiderLocation;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.RiderLocationRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TrackingService {

    private final OrderRepository orderRepository;
    private final RiderLocationRepository riderLocationRepository;
    private final UserRepository userRepository;
    public TrackingService(
            OrderRepository orderRepository,
            RiderLocationRepository riderLocationRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.riderLocationRepository = riderLocationRepository;
        this.userRepository = userRepository;
    }

    public TrackingResponse trackOrder(Long orderId, String email) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));
        var customer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (!"CUSTOMER".equals(customer.getRole())
                || !customer.getId().equals(order.getCustomerId())) {
            throw new RuntimeException(
                    "You are not authorized to track this order");
        }
        if (order.getCustomerId() == null) {
            throw new RuntimeException("Customer information missing");
        }

        if (order.getRiderId() == null) {
            throw new RuntimeException("Rider not assigned yet");
        }

        RiderLocation riderLocation =
                riderLocationRepository.findByRiderId(order.getRiderId())
                        .orElseThrow(() ->
                                new RuntimeException("Rider location not found"));

        double distance = calculateDistance(
                riderLocation.getLatitude(),
                riderLocation.getLongitude(),
                order.getCustomerLatitude(),
                order.getCustomerLongitude()
        );

        // Assume average delivery speed of 20 km/hour
        int etaMinutes = (int) Math.ceil(distance / 20.0 * 60);

        LocalDateTime estimatedDeliveryTime =
                LocalDateTime.now().plusMinutes(etaMinutes);

        TrackingResponse response = new TrackingResponse();

        response.setOrderId(order.getId());
        response.setOrderStatus(order.getStatus().name());
        response.setDispatchStatus(order.getDispatchStatus().name());
        response.setRiderId(order.getRiderId());
        response.setRiderLatitude(riderLocation.getLatitude());
        response.setRiderLongitude(riderLocation.getLongitude());
        response.setLastLocationUpdate(riderLocation.getLastUpdated());
        response.setEtaMinutes(etaMinutes);
        response.setEstimatedDeliveryTime(estimatedDeliveryTime);

        return response;
    }

    private double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {

        final int EARTH_RADIUS_KM = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
