package com.pragma.plazoleta.foodcourt.domain.model;

import java.time.Instant;

public record OrderStatusChange(
        Long orderId,
        Long customerId,
        Long restaurantId,
        Long employeeId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Instant changedAt
) {
    public static OrderStatusChange of(Order order, OrderStatus previousStatus, Long employeeId,
                                       Instant changedAt) {
        return new OrderStatusChange(order.getId(), order.getCustomerId(), order.getRestaurantId(),
                employeeId, previousStatus, order.getStatus(), changedAt);
    }
}