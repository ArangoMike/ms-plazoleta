package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.CustomerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotAssignedToEmployeeException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.INotificationPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ISecurityPinGeneratorPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MarkOrderReadyUseCaseTest {

    private static final Long EMPLOYEE_ID = 15L;
    private static final Long CUSTOMER_ID = 7L;
    private static final Long ORDER_ID = 1L;
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-19T17:00:00Z");
    private static final LocalDateTime CHANGED_AT = LocalDateTime.ofInstant(NOW, ZONE);
    private static final String PIN = "482913";
    private static final String PHONE = "+573005698325";

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IUserClientPort userClientPort;
    @Mock
    private INotificationPort notificationPort;
    @Mock
    private ISecurityPinGeneratorPort securityPinGeneratorPort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @Mock
    private ITraceabilityPort traceabilityPort;
    private MarkOrderReadyUseCase markOrderReadyUseCase;

    @BeforeEach
    void setUp() {
        markOrderReadyUseCase = new MarkOrderReadyUseCase(orderPersistencePort, userClientPort, notificationPort,
                securityPinGeneratorPort, authenticatedUserPort, traceabilityPort, Clock.fixed(NOW, ZONE));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(EMPLOYEE_ID);
        when(securityPinGeneratorPort.generate()).thenReturn(PIN);
        when(userClientPort.findPhoneByUserId(CUSTOMER_ID)).thenReturn(Optional.of(PHONE));
        when(orderPersistencePort.markReadyIfInPreparation(ORDER_ID, EMPLOYEE_ID, PIN)).thenReturn(true);
    }

    @Test
    void markOrderReady_byAssignedEmployee_movesToReadyAndSendsPinBySms() {
        Order order = orderInPreparationAssignedTo(EMPLOYEE_ID);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));

        Order result = markOrderReadyUseCase.markOrderReady(ORDER_ID);

        assertSame(order, result);
        assertEquals(OrderStatus.READY, result.getStatus());
        assertEquals(PIN, result.getSecurityPin());
        verify(orderPersistencePort).markReadyIfInPreparation(ORDER_ID, EMPLOYEE_ID, PIN);
        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(ORDER_ID, CUSTOMER_ID, 10L,
                EMPLOYEE_ID, OrderStatus.IN_PREPARATION, OrderStatus.READY, CHANGED_AT));
        verify(notificationPort).sendSms(PHONE, "Tu pedido #1 está listo. Preséntate con el pin 482913 para reclamarlo.");
    }

    @Test
    void markOrderReady_whenOrderDoesNotExist_throwsOrderNotFound() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));
        verify(notificationPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    void markOrderReady_byAnotherEmployee_throwsNotAssignedAndDoesNotNotify() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(orderInPreparationAssignedTo(99L)));

        assertThrows(OrderNotAssignedToEmployeeException.class,
                () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));
        verify(orderPersistencePort, never()).markReadyIfInPreparation(anyLong(), anyLong(), any());
        verify(notificationPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    void markOrderReady_whenNotInPreparation_throwsNotInPreparation() {
        Order order = orderInPreparationAssignedTo(EMPLOYEE_ID);
        order.setStatus(OrderStatus.READY);
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(order));

        assertThrows(OrderNotInPreparationException.class, () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));
        verify(notificationPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    void markOrderReady_whenCustomerDoesNotExist_throwsCustomerNotFoundBeforeUpdating() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(orderInPreparationAssignedTo(EMPLOYEE_ID)));
        when(userClientPort.findPhoneByUserId(CUSTOMER_ID)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));
        verify(orderPersistencePort, never()).markReadyIfInPreparation(anyLong(), anyLong(), any());
        verify(notificationPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    void markOrderReady_whenAtomicUpdateChangesNoRow_throwsNotInPreparationAndDoesNotNotify() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(orderInPreparationAssignedTo(EMPLOYEE_ID)));
        when(orderPersistencePort.markReadyIfInPreparation(ORDER_ID, EMPLOYEE_ID, PIN)).thenReturn(false);

        assertThrows(OrderNotInPreparationException.class, () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));
        verify(notificationPort, never()).sendSms(anyString(), anyString());
        verify(traceabilityPort, never()).registerStatusChange(any());
    }

    @Test
    void markOrderReady_whenTraceabilityFails_doesNotNotifyTheCustomer() {
        when(orderPersistencePort.findById(ORDER_ID)).thenReturn(Optional.of(orderInPreparationAssignedTo(EMPLOYEE_ID)));
        IllegalStateException failure = new IllegalStateException("traceability unavailable");
        doThrow(failure).when(traceabilityPort).registerStatusChange(any());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> markOrderReadyUseCase.markOrderReady(ORDER_ID));

        assertSame(failure, thrown);
        verify(notificationPort, never()).sendSms(anyString(), anyString());
    }

    private Order orderInPreparationAssignedTo(Long employeeId) {
        return new Order(ORDER_ID, CUSTOMER_ID, 10L, employeeId, OrderStatus.IN_PREPARATION, null,
                List.of(new OrderDish(3L, 2)), null);
    }
}
