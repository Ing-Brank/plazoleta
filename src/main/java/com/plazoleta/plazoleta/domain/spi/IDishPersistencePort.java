package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.PageResult;

import java.util.Optional;

public interface IDishPersistencePort {

    Dish save(Dish dish);

    Optional<Dish> findById(Long id);

    /** Solo platos activos; si category es null o vacía no se filtra por categoría. */
    PageResult<Dish> findActiveByRestaurant(Long restaurantId, String category, int page, int size);
}
