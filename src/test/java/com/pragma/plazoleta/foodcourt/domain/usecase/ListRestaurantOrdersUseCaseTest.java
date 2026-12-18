package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListRestaurantOrdersUseCaseTest {

    private static final Long EMPLOYEE_ID = 15L;
    private static final Long RESTAURANT_ID = 10L;

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @InjectMocks
    private ListRestaurantOrdersUseCase listRestaurantOrdersUseCase;

    @Test
    void listRestaurantOrders_whenEmployeeHasNoRestaurant_throwsEmployeeNotAssigned() {
        Pagination pagination = new Pagination(0, 10);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotAssignedToRestaurantException.class,
                () -> listRestaurantOrdersUseCase.listRestaurantOrders(OrderStatus.PENDING, pagination));

        verifyNoInteractions(orderPersistencePort);
    }

    @Test
    void listRestaurantOrders_returnsOrdersOfTheEmployeeRestaurantInTheRequestedStatus() {
        Pagination pagination = new Pagination(1, 5);
        PageResult<Order> expected = new PageResult<>(List.of(pendingOrder()), 1, 5, 6, 2);
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(RESTAURANT_ID));
        when(orderPersistencePort.findByRestaurantIdAndStatus(RESTAURANT_ID, OrderStatus.PENDING, pagination))
                .thenReturn(expected);

        PageResult<Order> result = listRestaurantOrdersUseCase.listRestaurantOrders(OrderStatus.PENDING, pagination);

        assertEquals(expected, result);
    }

    private Order pendingOrder() {
        return new Order(1L, 7L, RESTAURANT_ID, null, OrderStatus.PENDING, LocalDateTime.of(2026, 12, 17, 12, 0),
                List.of(new OrderDish(3L, 2)), null);
    }
}
