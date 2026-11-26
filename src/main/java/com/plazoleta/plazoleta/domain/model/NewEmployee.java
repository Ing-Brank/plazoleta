package com.plazoleta.plazoleta.domain.model;

import java.time.LocalDate;

public record NewEmployee(
        String name,
        String lastName,
        String document,
        String phone,
        LocalDate birthDate,
        String email,
        String password) {
}
