
package com.tomato.live.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrackingResponse {

    private Long orderId;
    private String orderStatus;
    private String dispatchStatus;

    private Long riderId;
    private Double riderLatitude;
    private Double riderLongitude;

    private LocalDateTime lastLocationUpdate;

    private Integer etaMinutes;
    private LocalDateTime estimatedDeliveryTime;
}
