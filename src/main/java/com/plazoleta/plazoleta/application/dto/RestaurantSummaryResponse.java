package com.plazoleta.plazoleta.application.dto;

/** Lo que ve el cliente al listar restaurantes: solo nombre y logo. */
public record RestaurantSummaryResponse(String name, String logoUrl) {
}
