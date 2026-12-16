package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateEmployeeUseCaseTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 2L;
    private static final Long OTHER_OWNER_ID = 3L;
    private static final Long EMPLOYEE_ID = 50L;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    @Mock
    private IUserClientPort userClientPort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private CreateEmployeeUseCase createEmployeeUseCase;

    @BeforeEach
    void setUp() {
        RestaurantOwnershipValidator ownershipValidator =
                new RestaurantOwnershipValidator(restaurantPersistencePort, authenticatedUserPort);
        createEmployeeUseCase = new CreateEmployeeUseCase(restaurantEmployeePersistencePort, userClientPort,
                ownershipValidator);
    }

    @Test
    void createEmployee_byRestaurantOwner_createsAccountAndAssignsIt() {
        Employee employee = newEmployee();
        givenRestaurantOwnedBy(OWNER_ID);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(userClientPort.createEmployeeAccount(employee)).thenReturn(EMPLOYEE_ID);

        Employee result = createEmployeeUseCase.createEmployee(employee);

        assertEquals(EMPLOYEE_ID, result.getId());
        assertEquals(RESTAURANT_ID, result.getRestaurantId());
        assertNull(result.getPassword());
        verify(restaurantEmployeePersistencePort).assignEmployeeToRestaurant(EMPLOYEE_ID, RESTAURANT_ID);
        verify(userClientPort, never()).deleteEmployeeAccount(any());
    }

    @Test
    void createEmployee_whenRestaurantDoesNotExist_throwsNotFoundAndDoesNotCallUsers() {
        Employee employee = newEmployee();
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> createEmployeeUseCase.createEmployee(employee));

        verifyNoInteractions(userClientPort, restaurantEmployeePersistencePort);
    }

    @Test
    void createEmployee_byOwnerOfAnotherRestaurant_throwsForbiddenAndDoesNotCallUsers() {
        Employee employee = newEmployee();
        givenRestaurantOwnedBy(OTHER_OWNER_ID);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);

        assertThrows(UserIsNotRestaurantOwnerException.class,
                () -> createEmployeeUseCase.createEmployee(employee));

        verifyNoInteractions(userClientPort, restaurantEmployeePersistencePort);
    }

    @Test
    void createEmployee_whenUserAlreadyExists_propagatesAndDoesNotAssign() {
        Employee employee = newEmployee();
        givenRestaurantOwnedBy(OWNER_ID);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(userClientPort.createEmployeeAccount(employee))
                .thenThrow(new UserAlreadyExistsException("Ya existe un usuario registrado con ese correo"));

        assertThrows(UserAlreadyExistsException.class, () -> createEmployeeUseCase.createEmployee(employee));

        verifyNoInteractions(restaurantEmployeePersistencePort);
    }

    @Test
    void createEmployee_whenAssignmentFails_deletesCreatedAccountAndRethrows() {
        Employee employee = newEmployee();
        givenRestaurantOwnedBy(OWNER_ID);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(userClientPort.createEmployeeAccount(employee)).thenReturn(EMPLOYEE_ID);
        RuntimeException databaseError = new IllegalStateException("database down");
        doThrow(databaseError).when(restaurantEmployeePersistencePort)
                .assignEmployeeToRestaurant(EMPLOYEE_ID, RESTAURANT_ID);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> createEmployeeUseCase.createEmployee(employee));

        assertSame(databaseError, thrown);
        verify(userClientPort).deleteEmployeeAccount(EMPLOYEE_ID);
    }

    @Test
    void createEmployee_whenCompensationAlsoFails_keepsOriginalErrorWithSuppressedOne() {
        Employee employee = newEmployee();
        givenRestaurantOwnedBy(OWNER_ID);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(userClientPort.createEmployeeAccount(employee)).thenReturn(EMPLOYEE_ID);
        RuntimeException databaseError = new IllegalStateException("database down");
        RuntimeException usersDown = new IllegalStateException("users down");
        doThrow(databaseError).when(restaurantEmployeePersistencePort)
                .assignEmployeeToRestaurant(EMPLOYEE_ID, RESTAURANT_ID);
        doThrow(usersDown).when(userClientPort).deleteEmployeeAccount(EMPLOYEE_ID);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> createEmployeeUseCase.createEmployee(employee));

        assertSame(databaseError, thrown);
        assertSame(usersDown, thrown.getSuppressed()[0]);
    }

    private void givenRestaurantOwnedBy(Long ownerId) {
        Restaurant restaurant = new Restaurant(RESTAURANT_ID, "La Fonda", "900123456",
                "Calle 1 # 2-3", "+573001234567", "https://example.com/logo.png", ownerId);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private Employee newEmployee() {
        return new Employee(null, RESTAURANT_ID, "Luis", "Gómez", "1122334455",
                "+573001112233", "luis@correo.com", "secret123");
    }
}