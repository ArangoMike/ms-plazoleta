package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;

public class CreateEmployeeUseCase implements ICreateEmployeeServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IUserClientPort userClientPort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public CreateEmployeeUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                                 IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
                                 IUserClientPort userClientPort,
                                 IAuthenticatedUserPort authenticatedUserPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.userClientPort = userClientPort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public Employee createEmployee(Employee employee) {
        validateRequesterOwnsRestaurant(employee.getRestaurantId());

        Long employeeId = userClientPort.createEmployeeAccount(employee);
        assignToRestaurantOrCompensate(employeeId, employee.getRestaurantId());

        employee.setId(employeeId);
        employee.setPassword(null);
        return employee;
    }

    private void validateRequesterOwnsRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(RestaurantNotFoundException::new);
        if (!restaurant.isOwnedBy(authenticatedUserPort.getCurrentUserId())) {
            throw new UserIsNotRestaurantOwnerException();
        }
    }

    private void assignToRestaurantOrCompensate(Long employeeId, Long restaurantId) {
        try {
            restaurantEmployeePersistencePort.assignEmployeeToRestaurant(employeeId, restaurantId);
        } catch (RuntimeException assignmentError) {
            compensateAccountCreation(employeeId, assignmentError);
            throw assignmentError;
        }
    }

    private void compensateAccountCreation(Long employeeId, RuntimeException assignmentError) {
        try {
            userClientPort.deleteEmployeeAccount(employeeId);
        } catch (RuntimeException compensationError) {
            assignmentError.addSuppressed(compensationError);
        }
    }
}