package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.NewEmployee;
import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;

public interface IEmployeeServicePort {

    RestaurantEmployee create(Long restaurantId, Long ownerId, NewEmployee employee);
}
