package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerHasOrderInProgressException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderDishesException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class CreateOrderUseCase implements ICreateOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;
    private final ITraceabilityPort traceabilityPort;
    private final Clock clock;

    public CreateOrderUseCase(IOrderPersistencePort orderPersistencePort,
                              IDishPersistencePort dishPersistencePort,
                              IRestaurantPersistencePort restaurantPersistencePort,
                              IAuthenticatedUserPort authenticatedUserPort,
                              ITraceabilityPort traceabilityPort,
                              Clock clock) {
        this.orderPersistencePort = orderPersistencePort;
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
        this.traceabilityPort = traceabilityPort;
        this.clock = clock;
    }

    @Override
    public Order createOrder(Order order) {
        order.validateDishes();
        validateRestaurantExists(order.getRestaurantId());

        Long customerId = authenticatedUserPort.getCurrentUserId();
        validateCustomerHasNoOrderInProgress(customerId);
        validateDishesBelongToRestaurant(order);

        order.place(customerId, LocalDateTime.now(clock));
        Order placed = orderPersistencePort.saveOrder(order);
        traceabilityPort.registerStatusChange(OrderStatusChange.of(placed, null, null,
                placed.getCreatedAt().atZone(clock.getZone()).toInstant()));
        return placed;
    }

    private void validateRestaurantExists(Long restaurantId) {
        if (!restaurantPersistencePort.existsById(restaurantId)) {
            throw new RestaurantNotFoundException();
        }
    }

    private void validateCustomerHasNoOrderInProgress(Long customerId) {
        if (orderPersistencePort.existsByCustomerIdAndStatusIn(customerId, OrderStatus.inProgress())) {
            throw new CustomerHasOrderInProgressException();
        }
    }

    private void validateDishesBelongToRestaurant(Order order) {
        Set<Long> dishIds = order.dishIds();
        List<Dish> dishes = dishPersistencePort.findAllByIds(dishIds);
        boolean allAvailable = dishes.size() == dishIds.size()
                && dishes.stream().allMatch(dish -> isAvailableIn(dish, order.getRestaurantId()));
        if (!allAvailable) {
            throw new InvalidOrderDishesException();
        }
    }

    private boolean isAvailableIn(Dish dish, Long restaurantId) {
        return restaurantId.equals(dish.getRestaurantId()) && dish.hasStatus(true);
    }
}
