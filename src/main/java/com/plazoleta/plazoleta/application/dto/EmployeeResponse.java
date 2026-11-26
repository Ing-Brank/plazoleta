package com.plazoleta.plazoleta.application.dto;

public record EmployeeResponse(
        Long employeeId,
        Long restaurantId,
        String name,
        String lastName,
        String email) {
}
