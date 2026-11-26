package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.CreateRestaurantRequest;
import com.plazoleta.plazoleta.application.dto.PageResponse;
import com.plazoleta.plazoleta.application.dto.RestaurantResponse;
import com.plazoleta.plazoleta.application.dto.RestaurantSummaryResponse;
import com.plazoleta.plazoleta.domain.api.IRestaurantServicePort;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import org.springframework.stereotype.Service;

@Service
public class RestaurantHandler {

    private final IRestaurantServicePort restaurantServicePort;

    public RestaurantHandler(IRestaurantServicePort restaurantServicePort) {
        this.restaurantServicePort = restaurantServicePort;
    }

    public RestaurantResponse create(CreateRestaurantRequest r) {
        Restaurant restaurant = new Restaurant(null, r.name(), r.nit(), r.address(),
                r.phone(), r.logoUrl(), r.ownerId());
        Restaurant saved = restaurantServicePort.create(restaurant);
        return new RestaurantResponse(saved.id(), saved.name(), saved.nit(), saved.address(),
                saved.phone(), saved.logoUrl(), saved.ownerId());
    }

    public PageResponse<RestaurantSummaryResponse> list(int page, int size) {
        PageResult<Restaurant> result = restaurantServicePort.list(page, size);
        return new PageResponse<>(
                result.content().stream()
                        .map(r -> new RestaurantSummaryResponse(r.name(), r.logoUrl()))
                        .toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages());
    }
}
