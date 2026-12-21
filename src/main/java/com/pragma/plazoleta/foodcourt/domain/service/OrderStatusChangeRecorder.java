package com.pragma.plazoleta.foodcourt.domain.service;

import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;

import java.time.Clock;
import java.time.Instant;

public class OrderStatusChangeRecorder {

    private final ITraceabilityPort traceabilityPort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final Clock clock;

    public OrderStatusChangeRecorder(ITraceabilityPort traceabilityPort,
                                     IRestaurantPersistencePort restaurantPersistencePort,
                                     Clock clock) {
        this.traceabilityPort = traceabilityPort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.clock = clock;
    }

    public void recordCreation(Order order) {
        register(order, null, null, order.getCreatedAt().atZone(clock.getZone()).toInstant());
    }

    public void record(Order order, OrderStatus previousStatus, Long employeeId) {
        register(order, previousStatus, employeeId, clock.instant());
    }

    private void register(Order order, OrderStatus previousStatus, Long employeeId, Instant changedAt) {
        Long ownerId = restaurantPersistencePort.findById(order.getRestaurantId())
                .map(Restaurant::getOwnerId)
                .orElseThrow(RestaurantNotFoundException::new);
        traceabilityPort.registerStatusChange(
                OrderStatusChange.of(order, ownerId, previousStatus, employeeId, changedAt));
    }
}
