package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantOrdersServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantEmployeePersistencePort;

public class ListRestaurantOrdersUseCase implements IListRestaurantOrdersServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public ListRestaurantOrdersUseCase(IOrderPersistencePort orderPersistencePort,
                                       IRestaurantEmployeePersistencePort restaurantEmployeePersistencePort,
                                       IAuthenticatedUserPort authenticatedUserPort) {
        this.orderPersistencePort = orderPersistencePort;
        this.restaurantEmployeePersistencePort = restaurantEmployeePersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public PageResult<Order> listRestaurantOrders(OrderStatus status, Pagination pagination) {
        Long employeeId = authenticatedUserPort.getCurrentUserId();
        Long restaurantId = restaurantEmployeePersistencePort.findRestaurantIdByEmployeeId(employeeId)
                .orElseThrow(EmployeeNotAssignedToRestaurantException::new);
        return orderPersistencePort.findByRestaurantIdAndStatus(restaurantId, status, pagination);
    }
}
