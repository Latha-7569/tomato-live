
package com.tomato.live.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    private Long restaurantId;

    private Double restaurantLatitude;

    private Double restaurantLongitude;

    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(unique = true)
    private String idempotencyKey;

    @Version
    private Long version;

    // Rider assigned to this order
    private Long riderId;

    // Dispatch tracking
    @Enumerated(EnumType.STRING)
    private DispatchStatus dispatchStatus;
    // Time when the rider offer expires
    private LocalDateTime offerExpiresAt;
    private Double customerLatitude;
    private Double customerLongitude;
    private String paymentStatus;
  
}
