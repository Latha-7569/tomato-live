
package com.tomato.live.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class PaymentWebhookRequest {

    private String eventId;

    private String eventType;

    private Long orderId;

    private String paymentStatus;
}
