package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.PageResult;

import java.util.Optional;

public interface IOrderPersistencePort {

    Order save(Order order);

    Optional<Order> findById(Long id);

    /** True si el cliente tiene un pedido PENDIENTE, EN_PREPARACION o LISTO. */
    boolean existsActiveByClient(Long clientId);

    /** Ordenados del más antiguo al más reciente. */
    PageResult<Order> findByRestaurantAndStatus(Long restaurantId, OrderStatus status, int page, int size);
}
