package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.IEmployeeServicePort;
import com.plazoleta.plazoleta.domain.exception.ForbiddenOperationException;
import com.plazoleta.plazoleta.domain.exception.ResourceNotFoundException;
import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.NewEmployee;
import com.plazoleta.plazoleta.domain.model.Restaurant;
import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;

public class EmployeeUseCase implements IEmployeeServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IRestaurantEmployeePersistencePort employeePersistencePort;
    private final IUserClientPort userClientPort;

    public EmployeeUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                           IRestaurantEmployeePersistencePort employeePersistencePort,
                           IUserClientPort userClientPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.employeePersistencePort = employeePersistencePort;
        this.userClientPort = userClientPort;
    }

    @Override
    public RestaurantEmployee create(Long restaurantId, Long ownerId, NewEmployee employee) {
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un restaurante con id " + restaurantId));

        if (!restaurant.ownerId().equals(ownerId)) {
            throw new ForbiddenOperationException("Solo el propietario del restaurante puede crear sus empleados");
        }

        ExternalUser created = userClientPort.createEmployee(employee);
        return employeePersistencePort.save(new RestaurantEmployee(created.id(), restaurantId));
    }
}
