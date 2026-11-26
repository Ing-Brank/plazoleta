package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.exception.ConflictException;
import com.plazoleta.plazoleta.domain.exception.DomainException;
import com.plazoleta.plazoleta.domain.exception.ExternalServiceException;
import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.Order;
import com.plazoleta.plazoleta.domain.model.OrderItem;
import com.plazoleta.plazoleta.domain.model.OrderStatus;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.domain.spi.INotificationPort;
import com.plazoleta.plazoleta.domain.spi.IOrderPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.ITraceabilityPort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderUseCaseTest {

    private static final Long CLIENT_ID = 5L;
    private static final Long EMPLOYEE_ID = 20L;

    @Mock private IOrderPersistencePort orderPersistencePort;
    @Mock private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock private IDishPersistencePort dishPersistencePort;
    @Mock private IRestaurantEmployeePersistencePort employeePersistencePort;
    @Mock private IUserClientPort userClientPort;
    @Mock private INotificationPort notificationPort;
    @Mock private ITraceabilityPort traceabilityPort;

    @InjectMocks
    private OrderUseCase useCase;

    private Restaurant restaurant() {
        return new Restaurant(1L, "Don Carlos", "900123456", "Calle 10", "+573001234567",
                "https://ejemplo.com/logo.png", 10L);
    }

    private Dish dish(Long id, Long restaurantId) {
        return new Dish(id, "Plato " + id, 20000, "Rico", "https://ejemplo.com/p.png",
                "Pizzas", true, restaurantId);
    }

    private Order order(OrderStatus status) {
        return new Order(50L, CLIENT_ID, 1L, status, null, null,
                LocalDateTime.of(2026, 1, 1, 10, 0), List.of(new OrderItem(100L, 2)));
    }

    // ---------- crear ----------
    @Test
    void create_ok_mergesRepeatedDishes() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(orderPersistencePort.existsActiveByClient(CLIENT_ID)).thenReturn(false);
        when(dishPersistencePort.findById(100L)).thenReturn(Optional.of(dish(100L, 1L)));
        when(dishPersistencePort.findById(101L)).thenReturn(Optional.of(dish(101L, 1L)));
        when(orderPersistencePort.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order saved = useCase.create(CLIENT_ID, 1L,
                List.of(new OrderItem(100L, 1), new OrderItem(100L, 2), new OrderItem(101L, 1)));

        assertEquals(OrderStatus.PENDIENTE, saved.status());
        assertEquals(2, saved.items().size());
        assertEquals(3, saved.items().get(0).quantity());
    }

    @Test
    void create_clientWithActiveOrder_throwsConflict() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(orderPersistencePort.existsActiveByClient(CLIENT_ID)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> useCase.create(CLIENT_ID, 1L, List.of(new OrderItem(100L, 1))));
        verify(orderPersistencePort, never()).save(any());
    }

    @Test
    void create_dishFromAnotherRestaurant_throwsDomainException() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(orderPersistencePort.existsActiveByClient(CLIENT_ID)).thenReturn(false);
        when(dishPersistencePort.findById(100L)).thenReturn(Optional.of(dish(100L, 2L)));

        assertThrows(DomainException.class,
                () -> useCase.create(CLIENT_ID, 1L, List.of(new OrderItem(100L, 1))));
        verify(orderPersistencePort, never()).save(any());
    }

    @Test
    void create_emptyItems_throwsDomainException() {
        assertThrows(DomainException.class, () -> useCase.create(CLIENT_ID, 1L, List.of()));
    }

    // ---------- asignar ----------
    @Test
    void assign_ok_setsChefAndStatus() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.PENDIENTE)));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));
        when(orderPersistencePort.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order assigned = useCase.assign(50L, EMPLOYEE_ID);

        assertEquals(OrderStatus.EN_PREPARACION, assigned.status());
        assertEquals(EMPLOYEE_ID, assigned.chefId());
    }

    @Test
    void assign_employeeFromAnotherRestaurant_throwsForbidden() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.PENDIENTE)));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(2L));

        assertThrows(ForbiddenOperationException.class, () -> useCase.assign(50L, EMPLOYEE_ID));
        verify(orderPersistencePort, never()).save(any());
    }

    // ---------- listo ----------
    @Test
    void markReady_ok_sendsSmsWithPin() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.EN_PREPARACION)));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));
        when(userClientPort.findById(CLIENT_ID))
                .thenReturn(Optional.of(new ExternalUser(CLIENT_ID, "CLIENTE", "+573003334455")));
        when(orderPersistencePort.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order ready = useCase.markReady(50L, EMPLOYEE_ID);

        assertEquals(OrderStatus.LISTO, ready.status());
        assertTrue(ready.securityPin().matches("\\d{6}"));
        verify(notificationPort).sendSms(eq("+573003334455"), contains(ready.securityPin()));
    }

    @Test
    void markReady_smsFails_orderIsNotSaved() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.EN_PREPARACION)));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));
        when(userClientPort.findById(CLIENT_ID))
                .thenReturn(Optional.of(new ExternalUser(CLIENT_ID, "CLIENTE", "+573003334455")));
        doThrow(new ExternalServiceException("falló")).when(notificationPort).sendSms(any(), any());

        assertThrows(ExternalServiceException.class, () -> useCase.markReady(50L, EMPLOYEE_ID));
        verify(orderPersistencePort, never()).save(any());
    }

    @Test
    void markReady_orderStillPending_throwsDomainException() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.PENDIENTE)));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));

        assertThrows(DomainException.class, () -> useCase.markReady(50L, EMPLOYEE_ID));
        verify(notificationPort, never()).sendSms(any(), any());
    }

    // ---------- entregar ----------
    @Test
    void deliver_ok_withCorrectPin() {
        when(orderPersistencePort.findById(50L))
                .thenReturn(Optional.of(order(OrderStatus.LISTO).withSecurityPin("123456")));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));
        when(orderPersistencePort.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order delivered = useCase.deliver(50L, EMPLOYEE_ID, "123456");

        assertEquals(OrderStatus.ENTREGADO, delivered.status());
    }

    @Test
    void deliver_wrongPin_throwsDomainException() {
        when(orderPersistencePort.findById(50L))
                .thenReturn(Optional.of(order(OrderStatus.LISTO).withSecurityPin("123456")));
        when(employeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.of(1L));

        assertThrows(DomainException.class, () -> useCase.deliver(50L, EMPLOYEE_ID, "000000"));
        verify(orderPersistencePort, never()).save(any());
    }

    // ---------- cancelar ----------
    @Test
    void cancel_ok_whenPending() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.PENDIENTE)));
        when(orderPersistencePort.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order cancelled = useCase.cancel(50L, CLIENT_ID);

        assertEquals(OrderStatus.CANCELADO, cancelled.status());
    }

    @Test
    void cancel_notPending_throwsDomainException() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.EN_PREPARACION)));

        assertThrows(DomainException.class, () -> useCase.cancel(50L, CLIENT_ID));
        verify(orderPersistencePort, never()).save(any());
    }

    @Test
    void cancel_orderOfAnotherClient_throwsForbidden() {
        when(orderPersistencePort.findById(50L)).thenReturn(Optional.of(order(OrderStatus.PENDIENTE)));

        assertThrows(ForbiddenOperationException.class, () -> useCase.cancel(50L, 99L));
        verify(orderPersistencePort, never()).save(any());
    }
}
