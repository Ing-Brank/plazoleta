package com.plazoleta.plazoleta.domain.model;

/** Cambio de estado de un pedido, que se envía al microservicio trazabilidad. */
public record TraceEvent(
        Long orderId,
        Long clientId,
        Long restaurantId,
        Long ownerId,
        Long employeeId,
        String previousStatus,
        String newStatus) {
}
