package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;

import java.util.Set;

public interface IOrderPersistencePort {

    Order saveOrder(Order order);

    boolean existsByCustomerIdAndStatusIn(Long customerId, Set<OrderStatus> statuses);
}
