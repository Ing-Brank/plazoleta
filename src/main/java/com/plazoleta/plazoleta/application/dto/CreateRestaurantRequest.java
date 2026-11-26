package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;

public record CreateRestaurantRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^(?!\\d+$).+$", message = "El nombre no puede contener solo números")
        String name,

        @NotBlank(message = "El NIT es obligatorio")
        @Pattern(regexp = "^\\d+$", message = "El NIT debe ser numérico")
        String nit,

        @NotBlank(message = "La dirección es obligatoria")
        String address,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El celular debe tener máximo 13 caracteres y puede iniciar con +")
        String phone,

        @NotBlank(message = "La URL del logo es obligatoria")
        @URL(message = "La URL del logo no es válida")
        String logoUrl,

        @NotNull(message = "El id del propietario es obligatorio")
        Long ownerId) {
}
