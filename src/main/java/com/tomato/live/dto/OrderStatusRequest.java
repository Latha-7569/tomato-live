package com.tomato.live.dto;

import com.tomato.live.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderStatusRequest {
    private OrderStatus status;
}