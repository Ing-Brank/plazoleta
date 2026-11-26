package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.CreateDishRequest;
import com.plazoleta.plazoleta.application.dto.DishResponse;
import com.plazoleta.plazoleta.application.dto.PageResponse;
import com.plazoleta.plazoleta.application.dto.UpdateDishRequest;
import com.plazoleta.plazoleta.application.handler.DishHandler;
import com.plazoleta.plazoleta.infrastructure.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class DishController {

    private final DishHandler dishHandler;

    public DishController(DishHandler dishHandler) {
        this.dishHandler = dishHandler;
    }

    /** PROPIETARIO crea un plato en su restaurante. */
    @PostMapping("/dishes")
    public ResponseEntity<DishResponse> create(@Valid @RequestBody CreateDishRequest request,
                                               @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dishHandler.create(request, user.id()));
    }

    /** PROPIETARIO modifica precio y descripción. */
    @PutMapping("/dishes/{id}")
    public ResponseEntity<DishResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody UpdateDishRequest request,
                                               @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(dishHandler.update(id, request, user.id()));
    }

    /** PROPIETARIO elimina (lógicamente) un plato. */
    @DeleteMapping("/dishes/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        dishHandler.delete(id, user.id());
        return ResponseEntity.noContent().build();
    }

    /** CLIENTE lista los platos activos de un restaurante, con filtro opcional por categoría. */
    @GetMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<PageResponse<DishResponse>> listByRestaurant(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(dishHandler.listByRestaurant(restaurantId, category, page, size));
    }
}
