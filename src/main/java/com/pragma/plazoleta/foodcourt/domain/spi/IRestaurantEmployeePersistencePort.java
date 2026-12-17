package com.pragma.plazoleta.foodcourt.domain.spi;

import java.util.Optional;

public interface IRestaurantEmployeePersistencePort {
    void assignEmployeeToRestaurant(Long employeeId, Long restaurantId);
    Optional<Long> findRestaurantIdByEmployeeId(Long employeeId);
}
