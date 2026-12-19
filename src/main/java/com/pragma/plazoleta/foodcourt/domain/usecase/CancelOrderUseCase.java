package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICancelOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;

import java.time.Clock;
import java.time.LocalDateTime;

public class CancelOrderUseCase implements ICancelOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final ITraceabilityPort traceabilityPort;
    private final Clock clock;

    public CancelOrderUseCase(IOrderPersistencePort orderPersistencePort,
                              IAuthenticatedUserPort authenticatedUserPort,
                              ITraceabilityPort traceabilityPort,
                              Clock clock) {
        this.orderPersistencePort = orderPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.traceabilityPort = traceabilityPort;
        this.clock = clock;
    }

    @Override
    public Order cancelOrder(Long orderId) {
        Long customerId = authenticatedUserPort.getCurrentUserId();
        Order order = orderPersistencePort.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        order.cancel(customerId);
        if (!orderPersistencePort.cancelIfPending(orderId, customerId)) {
            throw new OrderCannotBeCancelledException();
        }
        traceabilityPort.registerStatusChange(
                OrderStatusChange.of(order, OrderStatus.PENDING, null, LocalDateTime.now(clock)));
        return order;
    }
}
