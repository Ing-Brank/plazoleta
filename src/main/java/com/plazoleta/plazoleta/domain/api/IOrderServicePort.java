package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderItem;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.PageResult;

import java.util.List;

public interface IOrderServicePort {

    Order create(Long clientId, Long restaurantId, List<OrderItem> items);

    PageResult<Order> listByStatus(Long employeeId, OrderStatus status, int page, int size);

    Order assign(Long orderId, Long employeeId);

    Order markReady(Long orderId, Long employeeId);

    Order deliver(Long orderId, Long employeeId, String pin);

    Order cancel(Long orderId, Long clientId);
}
