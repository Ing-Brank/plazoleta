package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.PageResult;

public interface IDishServicePort {

    Dish create(Dish dish, Long ownerId);

    Dish update(Long dishId, Integer price, String description, Long ownerId);

    void delete(Long dishId, Long ownerId);

    PageResult<Dish> listByRestaurant(Long restaurantId, String category, int page, int size);
}
