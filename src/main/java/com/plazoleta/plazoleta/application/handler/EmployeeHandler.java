package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.CreateEmployeeRequest;
import com.plazoleta.plazoleta.application.dto.EmployeeResponse;
import com.plazoleta.plazoleta.domain.api.IEmployeeServicePort;
import com.plazoleta.plazoleta.domain.model.NewEmployee;
import com.plazoleta.plazoleta.domain.model.RestaurantEmployee;
import org.springframework.stereotype.Service;

@Service
public class EmployeeHandler {

    private final IEmployeeServicePort employeeServicePort;

    public EmployeeHandler(IEmployeeServicePort employeeServicePort) {
        this.employeeServicePort = employeeServicePort;
    }

    public EmployeeResponse create(Long restaurantId, CreateEmployeeRequest r, Long ownerId) {
        NewEmployee employee = new NewEmployee(r.name(), r.lastName(), r.document(),
                r.phone(), r.birthDate(), r.email(), r.password());
        RestaurantEmployee link = employeeServicePort.create(restaurantId, ownerId, employee);
        return new EmployeeResponse(link.employeeId(), link.restaurantId(),
                r.name(), r.lastName(), r.email());
    }
}
