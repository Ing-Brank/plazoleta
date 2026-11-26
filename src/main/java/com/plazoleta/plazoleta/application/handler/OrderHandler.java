package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.CreateOrderRequest;
import com.plazoleta.plazoleta.application.dto.DeliverOrderRequest;
import com.plazoleta.plazoleta.application.dto.OrderItemResponse;
import com.plazoleta.plazoleta.application.dto.OrderResponse;
import com.plazoleta.plazoleta.application.dto.PageResponse;
import com.plazoleta.plazoleta.domain.api.IOrderServicePort;
import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderItem;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderHandler {

    private final IOrderServicePort orderServicePort;

    public OrderHandler(IOrderServicePort orderServicePort) {
        this.orderServicePort = orderServicePort;
    }

    public OrderResponse create(CreateOrderRequest request, Long clientId) {
        List<OrderItem> items = request.items().stream()
                .map(i -> new OrderItem(i.dishId(), i.quantity()))
                .toList();
        return toResponse(orderServicePort.create(clientId, request.restaurantId(), items));
    }

    public PageResponse<OrderResponse> listByStatus(Long employeeId, OrderStatus status, int page, int size) {
        PageResult<Order> result = orderServicePort.listByStatus(employeeId, status, page, size);
        return new PageResponse<>(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    public OrderResponse assign(Long orderId, Long employeeId) {
        return toResponse(orderServicePort.assign(orderId, employeeId));
    }

    public OrderResponse markReady(Long orderId, Long employeeId) {
        return toResponse(orderServicePort.markReady(orderId, employeeId));
    }

    public OrderResponse deliver(Long orderId, DeliverOrderRequest request, Long employeeId) {
        return toResponse(orderServicePort.deliver(orderId, employeeId, request.pin()));
    }

    public OrderResponse cancel(Long orderId, Long clientId) {
        return toResponse(orderServicePort.cancel(orderId, clientId));
    }

    private OrderResponse toResponse(Order o) {
        return new OrderResponse(o.id(), o.clientId(), o.restaurantId(), o.status(), o.chefId(),
                o.createdAt(),
                o.items().stream().map(i -> new OrderItemResponse(i.dishId(), i.quantity())).toList());
    }
}
