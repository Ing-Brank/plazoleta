package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateDishRequest(
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser un entero positivo")
        Integer price,

        @NotBlank(message = "La descripción es obligatoria")
        String description) {
}
