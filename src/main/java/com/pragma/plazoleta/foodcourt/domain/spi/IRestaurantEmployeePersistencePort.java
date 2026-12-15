package com.pragma.plazoleta.foodcourt.domain.spi;

public interface IRestaurantEmployeePersistencePort {
    void assignEmployeeToRestaurant(Long employeeId, Long restaurantId);
}