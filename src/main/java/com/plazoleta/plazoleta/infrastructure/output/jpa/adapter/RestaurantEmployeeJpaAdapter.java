package com.plazoleta.plazoleta.infrastructure.output.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.infrastructure.output.jpa.entity.RestaurantEmployeeEntity;
import com.plazoleta.plazoleta.infrastructure.output.jpa.repository.IRestaurantEmployeeRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RestaurantEmployeeJpaAdapter implements IRestaurantEmployeePersistencePort {

    private final IRestaurantEmployeeRepository repository;

    public RestaurantEmployeeJpaAdapter(IRestaurantEmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public RestaurantEmployee save(RestaurantEmployee employee) {
        RestaurantEmployeeEntity entity = new RestaurantEmployeeEntity();
        entity.setEmployeeId(employee.employeeId());
        entity.setRestaurantId(employee.restaurantId());
        RestaurantEmployeeEntity saved = repository.save(entity);
        return new RestaurantEmployee(saved.getEmployeeId(), saved.getRestaurantId());
    }

    @Override
    public Optional<Long> findRestaurantIdByEmployeeId(Long employeeId) {
        return repository.findById(employeeId).map(RestaurantEmployeeEntity::getRestaurantId);
    }
}
