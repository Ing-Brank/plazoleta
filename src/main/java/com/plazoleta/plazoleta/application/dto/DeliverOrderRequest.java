package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DeliverOrderRequest(
        @NotBlank(message = "El PIN es obligatorio")
        @Pattern(regexp = "^\\d{6}$", message = "El PIN debe tener 6 dígitos")
        String pin) {
}
