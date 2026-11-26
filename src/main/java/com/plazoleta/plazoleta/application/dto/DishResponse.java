package com.plazoleta.plazoleta.application.dto;

public record DishResponse(
        Long id,
        String name,
        Integer price,
        String description,
        String imageUrl,
        String category,
        boolean active,
        Long restaurantId) {
}
