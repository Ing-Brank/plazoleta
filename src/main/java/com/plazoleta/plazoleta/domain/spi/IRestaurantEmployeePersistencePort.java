package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;

import java.util.Optional;

public interface IRestaurantEmployeePersistencePort {

    RestaurantEmployee save(RestaurantEmployee employee);

    Optional<Long> findRestaurantIdByEmployeeId(Long employeeId);
}
