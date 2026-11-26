package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.CreateEmployeeRequest;
import com.plazoleta.plazoleta.application.dto.EmployeeResponse;
import com.plazoleta.plazoleta.application.handler.EmployeeHandler;
import com.plazoleta.plazoleta.infrastructure.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
public class EmployeeController {

    private final EmployeeHandler employeeHandler;

    public EmployeeController(EmployeeHandler employeeHandler) {
        this.employeeHandler = employeeHandler;
    }

    /** PROPIETARIO crea un empleado y lo vincula a su restaurante. */
    @PostMapping("/{restaurantId}/employees")
    public ResponseEntity<EmployeeResponse> create(@PathVariable Long restaurantId,
                                                   @Valid @RequestBody CreateEmployeeRequest request,
                                                   @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeHandler.create(restaurantId, request, user.id()));
    }
}
