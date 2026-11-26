package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;

import java.util.Optional;

public interface IRestaurantPersistencePort {

    Restaurant save(Restaurant restaurant);

    Optional<Restaurant> findById(Long id);

    boolean existsByNit(String nit);

    /** Ordenados alfabéticamente por nombre. */
    PageResult<Restaurant> findAll(int page, int size);
}
