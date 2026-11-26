package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.IDishServicePort;
import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;

public class DishUseCase implements IDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;

    public DishUseCase(IDishPersistencePort dishPersistencePort,
                       IRestaurantPersistencePort restaurantPersistencePort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
    }

    @Override
    public Dish create(Dish dish, Long ownerId) {
        Restaurant restaurant = findRestaurant(dish.restaurantId());
        assertOwner(restaurant, ownerId);
        return dishPersistencePort.save(dish.withActive(true));
    }

    @Override
    public Dish update(Long dishId, Integer price, String description, Long ownerId) {
        Dish dish = findActiveDish(dishId);
        assertOwner(findRestaurant(dish.restaurantId()), ownerId);
        return dishPersistencePort.save(dish.withPriceAndDescription(price, description));
    }

    /** Eliminación lógica: el plato queda inactivo y deja de listarse. */
    @Override
    public void delete(Long dishId, Long ownerId) {
        Dish dish = findActiveDish(dishId);
        assertOwner(findRestaurant(dish.restaurantId()), ownerId);
        dishPersistencePort.save(dish.withActive(false));
    }

    @Override
    public PageResult<Dish> listByRestaurant(Long restaurantId, String category, int page, int size) {
        PaginationRules.validate(page, size);
        findRestaurant(restaurantId);
        return dishPersistencePort.findActiveByRestaurant(restaurantId, category, page, size);
    }

    private Restaurant findRestaurant(Long restaurantId) {
        return restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un restaurante con id " + restaurantId));
    }

    private Dish findActiveDish(Long dishId) {
        return dishPersistencePort.findById(dishId)
                .filter(Dish::active)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un plato con id " + dishId));
    }

    private void assertOwner(Restaurant restaurant, Long ownerId) {
        if (!restaurant.ownerId().equals(ownerId)) {
            throw new ForbiddenOperationException("Solo el propietario del restaurante puede gestionar sus platos");
        }
    }
}
