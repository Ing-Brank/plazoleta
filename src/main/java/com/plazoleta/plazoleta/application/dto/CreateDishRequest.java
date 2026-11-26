package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;

public record CreateDishRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser un entero positivo")
        Integer price,

        @NotBlank(message = "La descripción es obligatoria")
        String description,

        @NotBlank(message = "La URL de la imagen es obligatoria")
        @URL(message = "La URL de la imagen no es válida")
        String imageUrl,

        @NotBlank(message = "La categoría es obligatoria")
        String category,

        @NotNull(message = "El id del restaurante es obligatorio")
        Long restaurantId) {
}
