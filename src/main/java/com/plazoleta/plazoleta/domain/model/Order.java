package com.plazoleta.plazoleta.domain.model;

import java.time.LocalDateTime;
import java.util.List;

public record Order(
        Long id,
        Long clientId,
        Long restaurantId,
        OrderStatus status,
        Long chefId,
        String securityPin,
        LocalDateTime createdAt,
        List<OrderItem> items) {

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, clientId, restaurantId, newStatus, chefId, securityPin, createdAt, items);
    }

    public Order withChefId(Long newChefId) {
        return new Order(id, clientId, restaurantId, status, newChefId, securityPin, createdAt, items);
    }

    public Order withSecurityPin(String newPin) {
        return new Order(id, clientId, restaurantId, status, chefId, newPin, createdAt, items);
    }
}
