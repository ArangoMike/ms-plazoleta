package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AssignOrderUseCaseTest {

    private static final Long EMPLOYEE_ID = 15L;
    private static final Long RESTAURANT_ID = 10L;
    private static final Long ORDER_ID = 1L;
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-19T17:00:00Z");
    private static final LocalDateTime CHANGED_AT = LocalDateTime.ofInstant(NOW, ZONE);

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @Mock
    private ITraceabilityPort traceabilityPort;
    private AssignOrderUseCase assignOrderUseCase;

    @BeforeEach
    void setUp() {
        assignOrderUseCase = new AssignOrderUseCase(orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort, traceabilityPort, Clock.fixed(NOW, ZONE));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(RESTAURANT_ID));
    }

    @Test
    void assignOrder_withPendingOrderOfTheEmployeeRestaurant_assignsItAndMovesToInPreparation() {
        Order order = order(RESTAURANT_ID, null, OrderStatus.PENDING);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderPersistencePort.assignEmployeeIfPending(ORDER_ID, EMPLOYEE_ID)).thenReturn(true);

        Order result = assignOrderUseCase.assignOrder(ORDER_ID);

        assertSame(order, result);
        assertEquals(EMPLOYEE_ID, result.getEmployeeId());
        assertEquals(OrderStatus.IN_PREPARATION, result.getStatus());
        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(ORDER_ID, 7L, RESTAURANT_ID,
                EMPLOYEE_ID, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, CHANGED_AT));
    }

    @Test
    void assignOrder_whenEmployeeHasNoRestaurant_throwsEmployeeNotAssigned() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotAssignedToRestaurantException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));

        verify(orderPersistencePort, never()).findById(anyLong());
    }

    @Test
    void assignOrder_whenOrderDoesNotExist_throwsOrderNotFound() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));
    }

    @Test
    void assignOrder_whenOrderIsFromAnotherRestaurant_throwsOrderNotFromEmployeeRestaurant() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(99L, null, OrderStatus.PENDING)));

        assertThrows(OrderNotFromEmployeeRestaurantException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));

        verify(orderPersistencePort, never()).assignEmployeeIfPending(anyLong(), anyLong());
    }

    @Test
    void assignOrder_whenOrderIsNotPending_throwsOrderNotPending() {
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(order(RESTAURANT_ID, null, OrderStatus.CANCELLED)));

        assertThrows(OrderNotPendingException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));

        verify(orderPersistencePort, never()).assignEmployeeIfPending(anyLong(), anyLong());
    }

    @Test
    void assignOrder_whenAlreadyAssigned_throwsOrderAlreadyAssigned() {
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(order(RESTAURANT_ID, 20L, OrderStatus.IN_PREPARATION)));

        assertThrows(OrderAlreadyAssignedException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));

        verify(orderPersistencePort, never()).assignEmployeeIfPending(anyLong(), anyLong());
    }

    @Test
    void assignOrder_whenAnotherEmployeeTakesItFirst_throwsOrderAlreadyAssigned() {
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(order(RESTAURANT_ID, null, OrderStatus.PENDING)));
        when(orderPersistencePort.assignEmployeeIfPending(ORDER_ID, EMPLOYEE_ID)).thenReturn(false);

        assertThrows(OrderAlreadyAssignedException.class, () -> assignOrderUseCase.assignOrder(ORDER_ID));
        verify(traceabilityPort, never()).registerStatusChange(any());
    }

    private Order order(Long restaurantId, Long employeeId, OrderStatus status) {
        return new Order(ORDER_ID, 7L, restaurantId, employeeId, status, LocalDateTime.of(2026, 12, 17, 12, 0),
                List.of(new OrderDish(3L, 2)), null);
    }
}
