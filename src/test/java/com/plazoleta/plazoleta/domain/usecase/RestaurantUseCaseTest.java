package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.exception.ConflictException;
import com.plazoleta.plazoleta.domain.exception.DomainException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @Mock
    private IUserClientPort userClientPort;

    @InjectMocks
    private RestaurantUseCase useCase;

    private Restaurant restaurant() {
        return new Restaurant(null, "Don Carlos", "900123456", "Calle 10 # 5-20",
                "+573001234567", "https://ejemplo.com/logo.png", 5L);
    }

    @Test
    void create_ok() {
        when(userClientPort.findById(5L)).thenReturn(Optional.of(new ExternalUser(5L, "PROPIETARIO")));
        when(restaurantPersistencePort.existsByNit("900123456")).thenReturn(false);
        when(restaurantPersistencePort.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        Restaurant saved = useCase.create(restaurant());

        assertEquals(5L, saved.ownerId());
    }

    @Test
    void create_ownerNotFound_throwsNotFound() {
        when(userClientPort.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> useCase.create(restaurant()));
        verify(restaurantPersistencePort, never()).save(any());
    }

    @Test
    void create_userIsNotOwner_throwsDomainException() {
        when(userClientPort.findById(5L)).thenReturn(Optional.of(new ExternalUser(5L, "CLIENTE")));

        assertThrows(DomainException.class, () -> useCase.create(restaurant()));
        verify(restaurantPersistencePort, never()).save(any());
    }

    @Test
    void create_duplicatedNit_throwsConflict() {
        when(userClientPort.findById(5L)).thenReturn(Optional.of(new ExternalUser(5L, "PROPIETARIO")));
        when(restaurantPersistencePort.existsByNit("900123456")).thenReturn(true);

        assertThrows(ConflictException.class, () -> useCase.create(restaurant()));
        verify(restaurantPersistencePort, never()).save(any());
    }

    @Test
    void list_invalidSize_throwsDomainException() {
        assertThrows(DomainException.class, () -> useCase.list(0, 0));
    }
}
