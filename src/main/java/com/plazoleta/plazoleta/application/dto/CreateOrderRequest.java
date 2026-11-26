package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = "El id del restaurante es obligatorio")
        Long restaurantId,

        @NotEmpty(message = "El pedido debe incluir al menos un plato")
        @Valid
        List<OrderItemRequest> items) {
}
