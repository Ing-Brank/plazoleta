package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.ExternalUser;
import com.plazoleta.plazoleta.domain.model.NewEmployee;

import java.util.Optional;

/** Puerto de salida hacia el microservicio usuarios. */
public interface IUserClientPort {

    Optional<ExternalUser> findById(Long id);

    ExternalUser createEmployee(NewEmployee employee);
}
