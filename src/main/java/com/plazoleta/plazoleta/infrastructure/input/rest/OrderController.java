package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.CreateOrderRequest;
import com.plazoleta.plazoleta.application.dto.DeliverOrderRequest;
import com.plazoleta.plazoleta.application.dto.OrderResponse;
import com.plazoleta.plazoleta.application.dto.PageResponse;
import com.plazoleta.plazoleta.application.handler.OrderHandler;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.infrastructure.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderHandler orderHandler;

    public OrderController(OrderHandler orderHandler) {
        this.orderHandler = orderHandler;
    }

    /** CLIENTE realiza un pedido. */
    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request,
                                                @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderHandler.create(request, user.id()));
    }

    /** EMPLEADO lista los pedidos de su restaurante por estado (por defecto PENDIENTE). */
    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> list(
            @RequestParam(defaultValue = "PENDIENTE") OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(orderHandler.listByStatus(user.id(), status, page, size));
    }

    /** EMPLEADO se asigna el pedido: PENDIENTE a EN_PREPARACION. */
    @PatchMapping("/{id}/assign")
    public ResponseEntity<OrderResponse> assign(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(orderHandler.assign(id, user.id()));
    }

    /** EMPLEADO marca el pedido como LISTO y se envía el PIN por SMS al cliente. */
    @PatchMapping("/{id}/ready")
    public ResponseEntity<OrderResponse> ready(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(orderHandler.markReady(id, user.id()));
    }

    /** EMPLEADO entrega el pedido validando el PIN: LISTO a ENTREGADO. */
    @PatchMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliver(@PathVariable Long id,
                                                 @Valid @RequestBody DeliverOrderRequest request,
                                                 @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(orderHandler.deliver(id, request, user.id()));
    }

    /** CLIENTE cancela su pedido, solo si sigue PENDIENTE. */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.ok(orderHandler.cancel(id, user.id()));
    }
}
