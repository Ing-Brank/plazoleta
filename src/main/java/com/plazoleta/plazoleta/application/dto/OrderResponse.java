package com.plazoleta.plazoleta.application.dto;

import com.plazoleta.plazoleta.domain.model.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

/** El PIN de seguridad nunca se devuelve: solo le llega al cliente por SMS. */
public record OrderResponse(
        Long id,
        Long clientId,
        Long restaurantId,
        OrderStatus status,
        Long chefId,
        LocalDateTime createdAt,
        List<OrderItemResponse> items) {
}
