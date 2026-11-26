package com.plazoleta.plazoleta.application.dto;

public record RestaurantResponse(
        Long id,
        String name,
        String nit,
        String address,
        String phone,
        String logoUrl,
        Long ownerId) {
}
