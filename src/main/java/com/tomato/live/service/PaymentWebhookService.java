
package com.tomato.live.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tomato.live.dto.PaymentWebhookRequest;
import com.tomato.live.entity.Order;
import com.tomato.live.entity.PaymentWebhookEvent;
import com.tomato.live.repository.OrderRepository;
import com.tomato.live.repository.PaymentWebhookEventRepository;
import com.tomato.live.security.WebhookSignatureUtil;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
public class PaymentWebhookService {

    private final OrderRepository orderRepository;
    private final PaymentWebhookEventRepository eventRepository;
    private final ObjectMapper objectMapper;
    private final String webhookSecret;

    public PaymentWebhookService(
            OrderRepository orderRepository,
            PaymentWebhookEventRepository eventRepository,
            ObjectMapper objectMapper,
            @Value("${app.webhook.secret}") String webhookSecret) {

        this.orderRepository = orderRepository;
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
        this.webhookSecret = webhookSecret;
    }

    @Transactional
    public String processWebhook(
            String payload, String receivedSignature) throws Exception {

        String expectedSignature =
                WebhookSignatureUtil.generateSignature(
                        payload, webhookSecret);

        boolean valid = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                receivedSignature.getBytes(StandardCharsets.UTF_8));

        if (!valid) {
            throw new RuntimeException("Invalid webhook signature");
        }

        PaymentWebhookRequest request =
                objectMapper.readValue(payload, PaymentWebhookRequest.class);

        if (request.getEventId() == null
                || request.getEventId().isBlank()) {
            throw new RuntimeException("Event ID is required");
        }

        if (eventRepository.findByEventId(request.getEventId()).isPresent()) {
            return "Duplicate event ignored";
        }

        if (!"PAYMENT_SUCCESS".equals(request.getEventType())
                || !"SUCCESS".equals(request.getPaymentStatus())) {
            throw new RuntimeException("Unsupported payment event");
        }

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        PaymentWebhookEvent event = new PaymentWebhookEvent();
        event.setEventId(request.getEventId());
        event.setEventType(request.getEventType());
        event.setReceivedAt(java.time.LocalDateTime.now());

        eventRepository.save(event);

        // Payment processing will be connected to the Order entity
        // in the next step.
        eventRepository.save(event);

// Update the order payment status
        order.setPaymentStatus("SUCCESS");
        orderRepository.save(order);

        return "Payment successful. Order payment status updated";

    }
}
