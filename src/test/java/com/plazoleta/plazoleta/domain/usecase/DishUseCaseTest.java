package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishUseCaseTest {

    private static final Long OWNER_ID = 10L;

    @Mock
    private IDishPersistencePort dishPersistencePort;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;

    @InjectMocks
    private DishUseCase useCase;

    private Restaurant restaurant() {
        return new Restaurant(1L, "Don Carlos", "900123456", "Calle 10", "+573001234567",
                "https://ejemplo.com/logo.png", OWNER_ID);
    }

    private Dish dish() {
        return new Dish(7L, "Pizza", 20000, "Deliciosa", "https://ejemplo.com/pizza.png",
                "Pizzas", true, 1L);
    }

    @Test
    void create_ownerMatches_savesActiveDish() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(dishPersistencePort.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        Dish saved = useCase.create(dish().withActive(false), OWNER_ID);

        assertTrue(saved.active());
    }

    @Test
    void create_notTheOwner_throwsForbidden() {
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));

        assertThrows(ForbiddenOperationException.class, () -> useCase.create(dish(), 99L));
        verify(dishPersistencePort, never()).save(any());
    }

    @Test
    void update_ok_changesOnlyPriceAndDescription() {
        when(dishPersistencePort.findById(7L)).thenReturn(Optional.of(dish()));
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));
        when(dishPersistencePort.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        Dish updated = useCase.update(7L, 25000, "Nueva descripción", OWNER_ID);

        assertEquals(25000, updated.price());
        assertEquals("Nueva descripción", updated.description());
        assertEquals("Pizza", updated.name());
    }

    @Test
    void update_dishNotFound_throwsNotFound() {
        when(dishPersistencePort.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> useCase.update(7L, 25000, "Desc", OWNER_ID));
    }

    @Test
    void delete_ok_marksDishInactive() {
        when(dishPersistencePort.findById(7L)).thenReturn(Optional.of(dish()));
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));

        useCase.delete(7L, OWNER_ID);

        verify(dishPersistencePort).save(argThat(d -> !d.active()));
    }

    @Test
    void delete_notTheOwner_throwsForbidden() {
        when(dishPersistencePort.findById(7L)).thenReturn(Optional.of(dish()));
        when(restaurantPersistencePort.findById(1L)).thenReturn(Optional.of(restaurant()));

        assertThrows(ForbiddenOperationException.class, () -> useCase.delete(7L, 99L));
        verify(dishPersistencePort, never()).save(any());
    }
}
