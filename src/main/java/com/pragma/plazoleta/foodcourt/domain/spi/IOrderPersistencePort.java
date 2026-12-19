package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;

import java.util.Optional;
import java.util.Set;

public interface IOrderPersistencePort {
    Order saveOrder(Order order);
    boolean existsByCustomerIdAndStatusIn(Long customerId, Set<OrderStatus> statuses);
    PageResult<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, Pagination pagination);
    Optional<Order> findById(Long orderId);
    boolean assignEmployeeIfPending(Long orderId, Long employeeId);
    boolean markReadyIfInPreparation(Long orderId, Long employeeId, String securityPin);
    boolean deliverIfReady(Long orderId, String securityPin);
    boolean cancelIfPending(Long orderId, Long customerId);
}
