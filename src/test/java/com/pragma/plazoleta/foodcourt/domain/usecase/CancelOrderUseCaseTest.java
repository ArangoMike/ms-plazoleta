package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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
class CancelOrderUseCaseTest {

    private static final Long CUSTOMER_ID = 7L;
    private static final Long ORDER_ID = 1L;
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-19T17:00:00Z");
    private static final LocalDateTime CHANGED_AT = LocalDateTime.ofInstant(NOW, ZONE);

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @Mock
    private ITraceabilityPort traceabilityPort;
    private CancelOrderUseCase cancelOrderUseCase;

    @BeforeEach
    void setUp() {
        cancelOrderUseCase = new CancelOrderUseCase(orderPersistencePort, authenticatedUserPort, traceabilityPort, Clock.fixed(NOW, ZONE));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(CUSTOMER_ID);
    }

    @Test
    void cancelOrder_withOwnPendingOrder_movesToCancelled() {
        Order order = order(CUSTOMER_ID, OrderStatus.PENDING);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));
        when(orderPersistencePort.cancelIfPending(ORDER_ID, CUSTOMER_ID)).thenReturn(true);

        Order result = cancelOrderUseCase.cancelOrder(ORDER_ID);

        assertSame(order, result);
        assertEquals(OrderStatus.CANCELLED, result.getStatus());
        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(ORDER_ID, CUSTOMER_ID, 10L,
                null, OrderStatus.PENDING, OrderStatus.CANCELLED, CHANGED_AT));
    }

    @Test
    void cancelOrder_whenOrderDoesNotExist_throwsOrderNotFound() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> cancelOrderUseCase.cancelOrder(ORDER_ID));
    }

    @Test
    void cancelOrder_whenOrderBelongsToAnotherCustomer_throwsOrderNotFromCustomer() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(99L, OrderStatus.PENDING)));

        assertThrows(OrderNotFromCustomerException.class, () -> cancelOrderUseCase.cancelOrder(ORDER_ID));

        verify(orderPersistencePort, never()).cancelIfPending(anyLong(), anyLong());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = "PENDING", mode = EnumSource.Mode.EXCLUDE)
    void cancelOrder_whenOrderIsNotPending_throwsOrderCannotBeCancelled(OrderStatus status) {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(CUSTOMER_ID, status)));

        OrderCannotBeCancelledException exception = assertThrows(OrderCannotBeCancelledException.class,
                () -> cancelOrderUseCase.cancelOrder(ORDER_ID));

        assertEquals("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse", exception.getMessage());
        verify(orderPersistencePort, never()).cancelIfPending(anyLong(), anyLong());
    }

    @Test
    void cancelOrder_whenAnEmployeeTakesItAtTheSameTime_throwsOrderCannotBeCancelled() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order(CUSTOMER_ID, OrderStatus.PENDING)));
        when(orderPersistencePort.cancelIfPending(ORDER_ID, CUSTOMER_ID)).thenReturn(false);

        assertThrows(OrderCannotBeCancelledException.class, () -> cancelOrderUseCase.cancelOrder(ORDER_ID));
        verify(traceabilityPort, never()).registerStatusChange(any());
    }

    private Order order(Long customerId, OrderStatus status) {
        return new Order(ORDER_ID, customerId, 10L, null, status, LocalDateTime.of(2026, 12, 18, 12, 0),
                List.of(new OrderDish(3L, 2)), null);
    }
}
