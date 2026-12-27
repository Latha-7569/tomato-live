
package com.tomato.live.dispatch;

import com.tomato.live.entity.Order;
import com.tomato.live.entity.DispatchStatus;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.service.DispatchService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DispatchWorker {

    private final DispatchQueue dispatchQueue;
    private final DispatchService dispatchService;
    private final OrderRepository orderRepository;

    public DispatchWorker(
            DispatchQueue dispatchQueue,
            DispatchService dispatchService,
            OrderRepository orderRepository) {

        this.dispatchQueue = dispatchQueue;
        this.dispatchService = dispatchService;
        this.orderRepository = orderRepository;
    }

    // Process orders from the queue
   @Scheduled(fixedDelay = 500)
    public void processQueue() {

        Long orderId = dispatchQueue.pollOrder();

        if (orderId != null) {
            try {
                dispatchService.dispatchOrder(orderId);
            } catch (Exception exception) {
                System.out.println(
                        "Dispatch failed for order "
                                + orderId + ": "
                                + exception.getMessage());
            }
        }
    }

    // Retry pending orders every 5 seconds
    @Scheduled(fixedDelay = 5000)
    public void retryPendingOrders() {

        List<Order> pendingOrders =
                orderRepository.findByDispatchStatus(
                        DispatchStatus.PENDING);

        for (Order order : pendingOrders) {
            dispatchQueue.addOrder(order.getId());
        }
    }
    @Scheduled(fixedDelay = 5000)
    public void expireOffers() {

        List<Order> expiredOrders =
                orderRepository.findByDispatchStatusAndOfferExpiresAtBefore(
                        DispatchStatus.OFFERED,
                        java.time.LocalDateTime.now()
                );

        for (Order order : expiredOrders) {

            order.setDispatchStatus(DispatchStatus.PENDING);
            order.setRiderId(null);
            order.setOfferExpiresAt(null);

            orderRepository.save(order);

            dispatchQueue.addOrder(order.getId());

            System.out.println(
                    "Offer expired. Re-dispatching order: " + order.getId()
            );
        }
    }
}
