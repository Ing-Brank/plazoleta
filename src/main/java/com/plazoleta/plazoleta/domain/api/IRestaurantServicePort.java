package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;

public interface IRestaurantServicePort {

    Restaurant create(Restaurant restaurant);

    PageResult<Restaurant> list(int page, int size);
}
