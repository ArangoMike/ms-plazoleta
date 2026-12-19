package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidSecurityPinException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeliverOrderUseCaseTest {

    private static final Long EMPLOYEE_ID = 16L;
    private static final Long RESTAURANT_ID = 10L;
    private static final Long ORDER_ID = 1L;
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-19T17:00:00Z");
    private static final LocalDateTime CHANGED_AT = LocalDateTime.ofInstant(NOW, ZONE);
    private static final String PIN = "482913";

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @Mock
    private ITraceabilityPort traceabilityPort;
    private DeliverOrderUseCase deliverOrderUseCase;

    @BeforeEach
    void setUp() {
        deliverOrderUseCase = new DeliverOrderUseCase(orderPersistencePort, restaurantEmployeePersistencePort, authenticatedUserPort, traceabilityPort, Clock.fixed(NOW, ZONE));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(EMPLOYEE_ID);
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID))
                .thenReturn(Optional.of(RESTAURANT_ID));
    }

    @Test
    void deliverOrder_withReadyOrderAndMatchingPin_movesToDeliveredAndClearsPin() {
        Order order = order(RESTAURANT_ID, OrderStatus.READY, PIN);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderPersistencePort.deliverIfReady(ORDER_ID, PIN)).thenReturn(true);

        Order result = deliverOrderUseCase.deliverOrder(ORDER_ID, PIN);

        assertSame(order, result);
        assertEquals(OrderStatus.DELIVERED, result.getStatus());
        assertNull(result.getSecurityPin());
        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(ORDER_ID, 7L, RESTAURANT_ID,
                EMPLOYEE_ID, OrderStatus.READY, OrderStatus.DELIVERED, CHANGED_AT));
    }

    @Test
    void deliverOrder_byAnEmployeeOfTheRestaurantThatDidNotPrepareIt_isAllowed() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(RESTAURANT_ID, OrderStatus.READY, PIN)));
        when(orderPersistencePort.deliverIfReady(ORDER_ID, PIN)).thenReturn(true);

        assertEquals(OrderStatus.DELIVERED, deliverOrderUseCase.deliverOrder(ORDER_ID, PIN).getStatus());
    }

    @Test
    void deliverOrder_whenEmployeeHasNoRestaurant_throwsEmployeeNotAssigned() {
        when(restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(EMPLOYEE_ID)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotAssignedToRestaurantException.class,
                () -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN));

        verify(orderPersistencePort, never()).findById(anyLong());
    }

    @Test
    void deliverOrder_whenOrderDoesNotExist_throwsOrderNotFound() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN));
    }

    @Test
    void deliverOrder_whenOrderIsFromAnotherRestaurant_throwsOrderNotFromEmployeeRestaurant() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(99L, OrderStatus.READY, PIN)));

        assertThrows(OrderNotFromEmployeeRestaurantException.class,
                () -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN));

        verify(orderPersistencePort, never()).deliverIfReady(anyLong(), anyString());
    }

    @Test
    void deliverOrder_whenPinDoesNotMatch_throwsInvalidSecurityPin() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(RESTAURANT_ID, OrderStatus.READY, PIN)));

        assertThrows(InvalidSecurityPinException.class, () -> deliverOrderUseCase.deliverOrder(ORDER_ID, "000000"));

        verify(orderPersistencePort, never()).deliverIfReady(anyLong(), anyString());
    }

    @Test
    void deliverOrder_whenOrderIsNotReady_throwsOrderNotReady() {
        when(orderPersistencePort.findById(ORDER_ID))
                .thenReturn(Optional.of(order(RESTAURANT_ID, OrderStatus.DELIVERED, null)));

        assertThrows(OrderNotReadyException.class, () -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN));

        verify(orderPersistencePort, never()).deliverIfReady(anyLong(), anyString());
    }

    @Test
    void deliverOrder_whenAnotherEmployeeDeliversItFirst_throwsOrderNotReady() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(RESTAURANT_ID, OrderStatus.READY, PIN)));
        when(orderPersistencePort.deliverIfReady(ORDER_ID, PIN)).thenReturn(false);

        assertThrows(OrderNotReadyException.class, () -> deliverOrderUseCase.deliverOrder(ORDER_ID, PIN));
        verify(traceabilityPort, never()).registerStatusChange(any());
    }

    private Order order(Long restaurantId, OrderStatus status, String securityPin) {
        return new Order(ORDER_ID, 7L, restaurantId, 15L, status, LocalDateTime.of(2026, 12, 18, 12, 0),
                List.of(new OrderDish(3L, 2)), securityPin);
    }
}
