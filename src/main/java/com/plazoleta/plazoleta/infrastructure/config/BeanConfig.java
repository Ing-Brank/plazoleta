package com.plazoleta.plazoleta.infrastructure.config;

import com.plazoleta.plazoleta.domain.api.IDishServicePort;
import com.plazoleta.plazoleta.domain.api.IEmployeeServicePort;
import com.plazoleta.plazoleta.domain.api.IOrderServicePort;
import com.plazoleta.plazoleta.domain.api.IRestaurantServicePort;
import com.plazoleta.plazoleta.domain.spi.IDishPersistencePort;
import com.plazoleta.plazoleta.domain.spi.INotificationPort;
import com.plazoleta.plazoleta.domain.spi.IOrderPersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantEmployeePersistencePort;
import com.plazoleta.plazoleta.domain.spi.IRestaurantPersistencePort;
import com.plazoleta.plazoleta.domain.spi.ITraceabilityPort;
import com.plazoleta.plazoleta.domain.spi.IUserClientPort;
import com.plazoleta.plazoleta.domain.usecase.DishUseCase;
import com.plazoleta.plazoleta.domain.usecase.EmployeeUseCase;
import com.plazoleta.plazoleta.domain.usecase.OrderUseCase;
import com.plazoleta.plazoleta.domain.usecase.RestaurantUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public IRestaurantServicePort restaurantServicePort(IRestaurantPersistencePort restaurantPersistencePort,
                                                        IUserClientPort userClientPort) {
        return new RestaurantUseCase(restaurantPersistencePort, userClientPort);
    }

    @Bean
    public IDishServicePort dishServicePort(IDishPersistencePort dishPersistencePort,
                                            IRestaurantPersistencePort restaurantPersistencePort) {
        return new DishUseCase(dishPersistencePort, restaurantPersistencePort);
    }

    @Bean
    public IEmployeeServicePort employeeServicePort(IRestaurantPersistencePort restaurantPersistencePort,
                                                    IRestaurantEmployeePersistencePort employeePersistencePort,
                                                    IUserClientPort userClientPort) {
        return new EmployeeUseCase(restaurantPersistencePort, employeePersistencePort, userClientPort);
    }

    @Bean
    public IOrderServicePort orderServicePort(IOrderPersistencePort orderPersistencePort,
                                              IRestaurantPersistencePort restaurantPersistencePort,
                                              IDishPersistencePort dishPersistencePort,
                                              IRestaurantEmployeePersistencePort employeePersistencePort,
                                              IUserClientPort userClientPort,
                                              INotificationPort notificationPort,
                                              ITraceabilityPort traceabilityPort) {
        return new OrderUseCase(orderPersistencePort, restaurantPersistencePort, dishPersistencePort,
                employeePersistencePort, userClientPort, notificationPort, traceabilityPort);
    }
}
