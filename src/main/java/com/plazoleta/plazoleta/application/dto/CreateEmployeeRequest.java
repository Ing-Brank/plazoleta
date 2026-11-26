package com.plazoleta.plazoleta.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEmployeeRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String name,

        @NotBlank(message = "El apellido es obligatorio")
        String lastName,

        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "^\\d+$", message = "El documento debe ser numérico")
        String document,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El celular debe tener máximo 13 caracteres y puede iniciar con +")
        String phone,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe estar en el pasado")
        LocalDate birthDate,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 8, message = "La clave debe tener mínimo 8 caracteres")
        String password) {
}
