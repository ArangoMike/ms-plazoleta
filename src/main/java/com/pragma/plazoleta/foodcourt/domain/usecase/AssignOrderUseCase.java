package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IAssignOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;

import java.time.Clock;
import java.time.LocalDateTime;

public class AssignOrderUseCase implements IAssignOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final ITraceabilityPort traceabilityPort;
    private final Clock clock;

    public AssignOrderUseCase(IOrderPersistencePort orderPersistencePort,
                              IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
                              IAuthenticatedUserPort authenticatedUserPort,
                              ITraceabilityPort traceabilityPort,
                              Clock clock) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.traceabilityPort = traceabilityPort;
        this.clock = clock;
    }

    @Override
    public Order assignOrder(Long orderId) {
        Long employeeId = authenticatedUserPort.getCurrentUserId();
        Long restaurantId = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(employeeId)
                .orElseThrow(EmployeeNotAssignedToRestaurantException::new);
        Order order = orderPersistencePort.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        if (!order.belongsTo(restaurantId)) {
            throw new OrderNotFromEmployeeRestaurantException();
        }
        order.assignTo(employeeId);
        if (!orderPersistencePort.assignEmployeeIfPending(orderId, employeeId)) {
            throw new OrderAlreadyAssignedException();
        }
        traceabilityPort.registerStatusChange(
                OrderStatusChange.of(order, OrderStatus.PENDING, employeeId, LocalDateTime.now(clock)));
        return order;
    }
}
