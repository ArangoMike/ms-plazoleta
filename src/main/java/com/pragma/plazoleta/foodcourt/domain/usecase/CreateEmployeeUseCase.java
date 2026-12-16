package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateEmployeeServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;

public class CreateEmployeeUseCase implements ICreateEmployeeServicePort {

    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IUserClientPort userClientPort;
    private final RestaurantOwnershipValidator restaurantOwnershipValidator;

    public CreateEmployeeUseCase(IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
                                 IUserClientPort userClientPort,
                                 RestaurantOwnershipValidator restaurantOwnershipValidator) {
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.userClientPort = userClientPort;
        this.restaurantOwnershipValidator = restaurantOwnershipValidator;
    }

    @Override
    public Employee createEmployee(Employee employee) {
        restaurantOwnershipValidator.validateRequesterOwns(employee.getRestaurantId());

        Long employeeId = userClientPort.createEmployeeAccount(employee);
        assignToRestaurantOrCompensate(employeeId, employee.getRestaurantId());

        employee.setId(employeeId);
        employee.setPassword(null);
        return employee;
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