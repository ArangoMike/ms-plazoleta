package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICancelOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.service.OrderStatusChangeRecorder;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;

public class CancelOrderUseCase implements ICancelOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final OrderStatusChangeRecorder orderStatusChangeRecorder;

    public CancelOrderUseCase(IOrderPersistencePort orderPersistencePort,
                              IAuthenticatedUserPort authenticatedUserPort,
                              OrderStatusChangeRecorder orderStatusChangeRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.orderStatusChangeRecorder = orderStatusChangeRecorder;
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
        orderStatusChangeRecorder.record(order, OrderStatus.PENDING, null);
        return order;
    }
}
