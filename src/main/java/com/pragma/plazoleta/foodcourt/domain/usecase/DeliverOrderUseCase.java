package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IDeliverOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.service.OrderStatusChangeRecorder;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;

public class DeliverOrderUseCase implements IDeliverOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final OrderStatusChangeRecorder orderStatusChangeRecorder;

    public DeliverOrderUseCase(IOrderPersistencePort orderPersistencePort,
                               IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
                               IAuthenticatedUserPort authenticatedUserPort,
                               OrderStatusChangeRecorder orderStatusChangeRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.orderStatusChangeRecorder = orderStatusChangeRecorder;
    }

    @Override
    public Order deliverOrder(Long orderId, String securityPin) {
        Long employeeId = authenticatedUserPort.getCurrentUserId();
        Long restaurantId = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(employeeId)
                .orElseThrow(EmployeeNotAssignedToRestaurantException::new);
        Order order = orderPersistencePort.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        if (!order.belongsTo(restaurantId)) {
            throw new OrderNotFromEmployeeRestaurantException();
        }
        order.deliver(securityPin);
        if (!orderPersistencePort.deliverIfReady(orderId, securityPin)) {
            throw new OrderNotReadyException();
        }
        orderStatusChangeRecorder.record(order, OrderStatus.READY, employeeId);
        return order;
    }
}
