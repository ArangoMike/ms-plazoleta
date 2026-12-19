package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IMarkOrderReadyServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.INotificationPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ISecurityPinGeneratorPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;

import java.time.Clock;
import java.time.LocalDateTime;

public class MarkOrderReadyUseCase implements IMarkOrderReadyServicePort {

    private static final String READY_MESSAGE =
            "Tu pedido #%d está listo. Preséntate con el pin %s para reclamarlo.";

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort userClientPort;
    private final INotificationPort notificationPort;
    private final ISecurityPinGeneratorPort securityPinGeneratorPort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final ITraceabilityPort traceabilityPort;
    private final Clock clock;

    public MarkOrderReadyUseCase(IOrderPersistencePort orderPersistencePort,
                                 IUserClientPort userClientPort,
                                 INotificationPort notificationPort,
                                 ISecurityPinGeneratorPort securityPinGeneratorPort,
                                 IAuthenticatedUserPort authenticatedUserPort,
                                 ITraceabilityPort traceabilityPort,
                                 Clock clock) {
        this.orderPersistencePort = orderPersistencePort;
        this.userClientPort = userClientPort;
        this.notificationPort = notificationPort;
        this.securityPinGeneratorPort = securityPinGeneratorPort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.traceabilityPort = traceabilityPort;
        this.clock = clock;
    }

    @Override
    public Order markOrderReady(Long orderId) {
        Long employeeId = authenticatedUserPort.getCurrentUserId();
        Order order = orderPersistencePort.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        order.markReady(employeeId, securityPinGeneratorPort.generate());
        String customerPhone = userClientPort.findPhoneByUserId(order.getCustomerId())
                .orElseThrow(CustomerNotFoundException::new);
        if (!orderPersistencePort.markReadyIfInPreparation(orderId, employeeId, order.getSecurityPin())) {
            throw new OrderNotInPreparationException();
        }
        traceabilityPort.registerStatusChange(
                OrderStatusChange.of(order, OrderStatus.IN_PREPARATION, employeeId, LocalDateTime.now(clock)));
        notificationPort.sendSms(customerPhone,
                READY_MESSAGE.formatted(order.getId(), order.getSecurityPin()));
        return order;
    }
}
