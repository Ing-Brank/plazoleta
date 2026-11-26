package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.CreateDishRequest;
import com.plazoleta.plazoleta.application.dto.DishResponse;
import com.plazoleta.plazoleta.application.dto.PageResponse;
import com.plazoleta.plazoleta.application.dto.UpdateDishRequest;
import com.plazoleta.plazoleta.domain.api.IDishServicePort;
import com.plazoleta.plazoleta.domain.model.Dish;
import com.plazoleta.plazoleta.domain.model.PageResult;
import org.springframework.stereotype.Service;

@Service
public class DishHandler {

    private final IDishServicePort dishServicePort;

    public DishHandler(IDishServicePort dishServicePort) {
        this.dishServicePort = dishServicePort;
    }

    public DishResponse create(CreateDishRequest r, Long ownerId) {
        Dish dish = new Dish(null, r.name(), r.price(), r.description(), r.imageUrl(),
                r.category(), true, r.restaurantId());
        return toResponse(dishServicePort.create(dish, ownerId));
    }

    public DishResponse update(Long dishId, UpdateDishRequest r, Long ownerId) {
        return toResponse(dishServicePort.update(dishId, r.price(), r.description(), ownerId));
    }

    public void delete(Long dishId, Long ownerId) {
        dishServicePort.delete(dishId, ownerId);
    }

    public PageResponse<DishResponse> listByRestaurant(Long restaurantId, String category, int page, int size) {
        PageResult<Dish> result = dishServicePort.listByRestaurant(restaurantId, category, page, size);
        return new PageResponse<>(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }

    private DishResponse toResponse(Dish d) {
        return new DishResponse(d.id(), d.name(), d.price(), d.description(), d.imageUrl(),
                d.category(), d.active(), d.restaurantId());
    }
}
