package com.plazoleta.plazoleta.infrastructure.output.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderItem;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.spi.IOrderPersistencePort;
import com.plazoleta.plazoleta.infrastructure.output.jpa.entity.OrderEntity;
import com.plazoleta.plazoleta.infrastructure.output.jpa.entity.OrderItemEmbeddable;
import com.plazoleta.plazoleta.infrastructure.output.jpa.repository.IOrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class OrderJpaAdapter implements IOrderPersistencePort {

    private static final List<OrderStatus> ACTIVE_STATUSES =
            List.of(OrderStatus.PENDIENTE, OrderStatus.EN_PREPARACION, OrderStatus.LISTO);

    private final IOrderRepository repository;

    public OrderJpaAdapter(IOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Order save(Order order) {
        return toDomain(repository.save(toEntity(order)));
    }

    @Override
    public Optional<Order> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsActiveByClient(Long clientId) {
        return repository.existsByClientIdAndStatusIn(clientId, ACTIVE_STATUSES);
    }

    @Override
    public PageResult<Order> findByRestaurantAndStatus(Long restaurantId, OrderStatus status, int page, int size) {
        Page<OrderEntity> result = repository.findByRestaurantIdAndStatus(
                restaurantId, status, PageRequest.of(page, size, Sort.by("createdAt").ascending()));
        return new PageResult<>(result.getContent().stream().map(this::toDomain).toList(),
                page, size, result.getTotalElements());
    }

    private OrderEntity toEntity(Order o) {
        OrderEntity e = new OrderEntity();
        e.setId(o.id());
        e.setClientId(o.clientId());
        e.setRestaurantId(o.restaurantId());
        e.setStatus(o.status());
        e.setChefId(o.chefId());
        e.setSecurityPin(o.securityPin());
        e.setCreatedAt(o.createdAt());
        List<OrderItemEmbeddable> items = new ArrayList<>();
        for (OrderItem i : o.items()) {
            items.add(new OrderItemEmbeddable(i.dishId(), i.quantity()));
        }
        e.setItems(items);
        return e;
    }

    private Order toDomain(OrderEntity e) {
        List<OrderItem> items = e.getItems().stream()
                .map(i -> new OrderItem(i.getDishId(), i.getQuantity()))
                .toList();
        return new Order(e.getId(), e.getClientId(), e.getRestaurantId(), e.getStatus(),
                e.getChefId(), e.getSecurityPin(), e.getCreatedAt(), items);
    }
}
