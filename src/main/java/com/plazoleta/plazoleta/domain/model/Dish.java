package com.plazoleta.plazoleta.domain.model;

public record Dish(
        Long id,
        String name,
        Integer price,
        String description,
        String imageUrl,
        String category,
        boolean active,
        Long restaurantId) {

    public Dish withActive(boolean newActive) {
        return new Dish(id, name, price, description, imageUrl, category, newActive, restaurantId);
    }

    public Dish withPriceAndDescription(Integer newPrice, String newDescription) {
        return new Dish(id, name, newPrice, newDescription, imageUrl, category, active, restaurantId);
    }
}
