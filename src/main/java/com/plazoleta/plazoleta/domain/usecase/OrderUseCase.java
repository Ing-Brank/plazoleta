package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.IOrderServicePort;
import com.plazoleta.plazoleta.domain.exception.ConflictException;
import com.plazoleta.plazoleta.domain.exception.DomainException;
import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderItem;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.model.TraceEvent;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.domain.spi.INotificationPort;
import com.plazoleta.plazoleta.domain.spi.IOrderPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.ITraceabilityPort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderUseCase implements IOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantEmployeePersistencePort employeePersistencePort;
    private final IUserClientPort userClientPort;
    private final INotificationPort notificationPort;
    private final ITraceabilityPort traceabilityPort;

    private final SecureRandom random = new SecureRandom();

    public OrderUseCase(IOrderPersistencePort orderPersistencePort,
                        IRestaurantPersistencePort restaurantPersistencePort,
                        IDishPersistencePort dishPersistencePort,
                        IRestaurantEmployeePersistencePort employeePersistencePort,
                        IUserClientPort userClientPort,
                        INotificationPort notificationPort,
                        ITraceabilityPort traceabilityPort) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
        this.employeePersistencePort = employeePersistencePort;
        this.userClientPort = userClientPort;
        this.notificationPort = notificationPort;
        this.traceabilityPort = traceabilityPort;
    }

    @Override
    public Order create(Long clientId, Long restaurantId, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new DomainException("El pedido debe incluir al menos un plato");
        }
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un restaurante con id " + restaurantId));

        if (orderPersistencePort.existsActiveByClient(clientId)) {
            throw new ConflictException(
                    "Ya tienes un pedido en proceso; podrás hacer otro cuando esté entregado o cancelado");
        }

        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (OrderItem item : items) {
            if (item.quantity() < 1) {
                throw new DomainException("La cantidad de cada plato debe ser mayor a 0");
            }
            validateDish(item.dishId(), restaurantId);
            merged.merge(item.dishId(), item.quantity(), Integer::sum);
        }
        List<OrderItem> mergedItems = merged.entrySet().stream()
                .map(e -> new OrderItem(e.getKey(), e.getValue()))
                .toList();

        Order saved = orderPersistencePort.save(new Order(null, clientId, restaurantId,
                OrderStatus.PENDIENTE, null, null, LocalDateTime.now(), mergedItems));

        traceabilityPort.record(new TraceEvent(saved.id(), clientId, restaurantId,
                restaurant.ownerId(), null, null, OrderStatus.PENDIENTE.name()));
        return saved;
    }

    @Override
    public PageResult<Order> listByStatus(Long employeeId, OrderStatus status, int page, int size) {
        PaginationRules.validate(page, size);
        Long restaurantId = restaurantOfEmployee(employeeId);
        return orderPersistencePort.findByRestaurantAndStatus(restaurantId, status, page, size);
    }

    @Override
    public Order assign(Long orderId, Long employeeId) {
        Order order = findOrder(orderId);
        assertSameRestaurant(order, restaurantOfEmployee(employeeId));
        if (order.status() != OrderStatus.PENDIENTE) {
            throw new DomainException("Solo se pueden tomar pedidos en estado PENDIENTE");
        }
        Order updated = orderPersistencePort.save(
                order.withStatus(OrderStatus.EN_PREPARACION).withChefId(employeeId));
        trace(updated, employeeId, OrderStatus.PENDIENTE);
        return updated;
    }

    @Override
    public Order markReady(Long orderId, Long employeeId) {
        Order order = findOrder(orderId);
        assertSameRestaurant(order, restaurantOfEmployee(employeeId));
        if (order.status() != OrderStatus.EN_PREPARACION) {
            throw new DomainException("Solo se pueden marcar como LISTO los pedidos EN_PREPARACION");
        }

        ExternalUser client = userClientPort.findById(order.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el cliente del pedido"));
        if (client.phone() == null || client.phone().isBlank()) {
            throw new DomainException("El cliente no tiene un celular registrado para enviar el PIN");
        }

        String pin = String.format("%06d", random.nextInt(1_000_000));
        // Si el SMS falla, se lanza la excepción y el pedido NO cambia de estado.
        notificationPort.sendSms(client.phone(),
                "Tu pedido #" + order.id() + " está listo. Tu PIN de seguridad para reclamarlo es: " + pin);

        Order updated = orderPersistencePort.save(
                order.withStatus(OrderStatus.LISTO).withSecurityPin(pin));
        trace(updated, employeeId, OrderStatus.EN_PREPARACION);
        return updated;
    }

    @Override
    public Order deliver(Long orderId, Long employeeId, String pin) {
        Order order = findOrder(orderId);
        assertSameRestaurant(order, restaurantOfEmployee(employeeId));
        if (order.status() != OrderStatus.LISTO) {
            throw new DomainException("Solo se pueden entregar los pedidos en estado LISTO");
        }
        if (order.securityPin() == null || !order.securityPin().equals(pin)) {
            throw new DomainException("El PIN de seguridad es incorrecto");
        }
        Order updated = orderPersistencePort.save(order.withStatus(OrderStatus.ENTREGADO));
        trace(updated, employeeId, OrderStatus.LISTO);
        return updated;
    }

    @Override
    public Order cancel(Long orderId, Long clientId) {
        Order order = findOrder(orderId);
        if (!order.clientId().equals(clientId)) {
            throw new ForbiddenOperationException("Este pedido no te pertenece");
        }
        if (order.status() != OrderStatus.PENDIENTE) {
            throw new DomainException(
                    "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse");
        }
        Order updated = orderPersistencePort.save(order.withStatus(OrderStatus.CANCELADO));
        trace(updated, null, OrderStatus.PENDIENTE);
        return updated;
    }

    private Order findOrder(Long orderId) {
        return orderPersistencePort.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un pedido con id " + orderId));
    }

    private Long restaurantOfEmployee(Long employeeId) {
        return employeePersistencePort.findRestaurantIdByEmployeeId(employeeId)
                .orElseThrow(() -> new ForbiddenOperationException(
                        "No estás vinculado a ningún restaurante"));
    }

    private void assertSameRestaurant(Order order, Long restaurantId) {
        if (!order.restaurantId().equals(restaurantId)) {
            throw new ForbiddenOperationException("El pedido no pertenece a tu restaurante");
        }
    }

    private void validateDish(Long dishId, Long restaurantId) {
        Dish dish = dishPersistencePort.findById(dishId)
                .filter(Dish::active)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el plato con id " + dishId));
        if (!dish.restaurantId().equals(restaurantId)) {
            throw new DomainException("El plato " + dishId + " no pertenece al restaurante seleccionado");
        }
    }

    private void trace(Order order, Long employeeId, OrderStatus previous) {
        Long ownerId = restaurantPersistencePort.findById(order.restaurantId())
                .map(Restaurant::ownerId)
                .orElse(null);
        traceabilityPort.record(new TraceEvent(order.id(), order.clientId(), order.restaurantId(),
                ownerId, employeeId, previous.name(), order.status().name()));
    }
}
