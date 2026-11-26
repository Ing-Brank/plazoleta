package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.NewEmployee;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeUseCaseTest {

    private static final Long OWNER_ID = 10L;

    @Mock private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock private IRestaurantEmployeePersistencePort employeePersistencePort;
    @Mock private IUserClientPort userClientPort;

    @InjectMocks
    private EmployeeUseCase useCase;

    private Restaurant restaurant() {
        return new Restaurant(1L, "Don Carlos", "900123456", "Calle 10", "+573001234567",
                "https://ejemplo.com/logo.png", OWNER_ID);
    }

    private NewEmployee employee() {
        return new NewEmployee("Pedro", "Gómez", "1098765432", "+573002223344",
                LocalDate.of(1995, 3, 10), "chef@correo.com", "Clave1234");
    }

    @Test
    void create_ok_linksEmployeeToRestaurant() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(userClientPort.createEmployee(any(NewEmployee.class)))
                .thenReturn(new ExternalUser(30L, "EMPLEADO", "+573002223344"));
        when(employeePersistencePort.save(any(RestaurantEmployee.class))).thenAnswer(inv -> inv.getArgument(0));

        RestaurantEmployee link = useCase.create(1L, OWNER_ID, employee());

        assertEquals(30L, link.employeeId());
        assertEquals(1L, link.restaurantId());
    }

    @Test
    void create_notTheOwner_throwsForbidden() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));

        assertThrows(ForbiddenOperationException.class, () -> useCase.create(1L, 99L, employee()));
        verify(userClientPort, never()).createEmployee(any());
    }

    @Test
    void create_restaurantNotFound_throwsNotFound() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.create(1L, OWNER_ID, employee()));
    }
}
