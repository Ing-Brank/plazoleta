package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.IRestaurantServicePort;
import com.plazoleta.plazoleta.domain.exception.ConflictException;
import com.plazoleta.plazoleta.domain.exception.DomainException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;

public class RestaurantUseCase implements IRestaurantServicePort {

    private static final String OWNER_ROLE = "PROPIETARIO";

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort userClientPort;

    public RestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                             IUserClientPort userClientPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userClientPort = userClientPort;
    }

    @Override
    public Restaurant create(Restaurant restaurant) {
        ExternalUser owner = userClientPort.findById(restaurant.ownerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un usuario con id " + restaurant.ownerId()));

        if (!OWNER_ROLE.equals(owner.role())) {
            throw new DomainException("El usuario indicado no tiene el rol de propietario");
        }
        if (restaurantPersistencePort.existsByNit(restaurant.nit())) {
            throw new ConflictException("Ya existe un restaurante con ese NIT");
        }
        return restaurantPersistencePort.save(restaurant);
    }

    @Override
    public PageResult<Restaurant> list(int page, int size) {
        PaginationRules.validate(page, size);
        return restaurantPersistencePort.findAll(page, size);
    }
}
