package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.CustomerHasOrderInProgressException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderDishesException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    private static final Long CUSTOMER_ID = 7L;
    private static final Long RESTAURANT_ID = 10L;
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-16T20:30:00Z");

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @Mock
    private ITraceabilityPort traceabilityPort;

    private CreateOrderUseCase createOrderUseCase;

    @BeforeEach
    void setUp() {
        createOrderUseCase = new CreateOrderUseCase(orderPersistencePort, dishPersistencePort,
                restaurantPersistencePort, authenticatedUserPort, traceabilityPort, Clock.fixed(NOW, ZONE));
    }

    @Test
    void createOrder_withValidData_savesPendingOrderOfTheAuthenticatedCustomer() {
        Order order = order(List.of(new OrderDish(1L, 2), new OrderDish(2L, 1)));
        givenRestaurantExists();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(CUSTOMER_ID);
        when(orderPersistencePort.existsByCustomerIdAndStatusIn(CUSTOMER_ID, OrderStatus.inProgress()))
                .thenReturn(false);
        when(dishPersistencePort.findAllByIds(Set.of(1L, 2L)))
                .thenReturn(List.of(dish(1L, RESTAURANT_ID, true), dish(2L, RESTAURANT_ID, true)));
        LocalDateTime createdAt = LocalDateTime.ofInstant(NOW, ZONE);
        Order saved = new Order(99L, CUSTOMER_ID, RESTAURANT_ID, null, OrderStatus.PENDING, createdAt,
                order.getDishes(), null);
        when(orderPersistencePort.saveOrder(any(Order.class))).thenReturn(saved);

        Order result = createOrderUseCase.createOrder(order);

        assertSame(saved, result);
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderPersistencePort).saveOrder(captor.capture());
        Order toSave = captor.getValue();
        assertNull(toSave.getId());
        assertNull(toSave.getEmployeeId());
        assertEquals(CUSTOMER_ID, toSave.getCustomerId());
        assertEquals(RESTAURANT_ID, toSave.getRestaurantId());
        assertEquals(OrderStatus.PENDING, toSave.getStatus());
        assertEquals(LocalDateTime.ofInstant(NOW, ZONE), toSave.getCreatedAt());
        assertEquals(2, toSave.getDishes().size());
        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(99L, CUSTOMER_ID, RESTAURANT_ID,
                null, null, OrderStatus.PENDING, createdAt));
    }

    @Test
    void createOrder_withoutDishes_throwsEmptyOrderWithoutQueryingPersistence() {
        Order order = order(List.of());

        assertThrows(EmptyOrderException.class, () -> createOrderUseCase.createOrder(order));

        verifyNoInteractions(restaurantPersistencePort, orderPersistencePort, dishPersistencePort);
    }

    @Test
    void createOrder_withNonPositiveQuantity_throwsInvalidOrderQuantity() {
        Order order = order(List.of(new OrderDish(1L, 0)));

        assertThrows(InvalidOrderQuantityException.class, () -> createOrderUseCase.createOrder(order));

        verifyNoInteractions(restaurantPersistencePort, orderPersistencePort, dishPersistencePort);
    }

    @Test
    void createOrder_withRepeatedDish_throwsRepeatedOrderDish() {
        Order order = order(List.of(new OrderDish(1L, 1), new OrderDish(1L, 3)));

        assertThrows(RepeatedOrderDishException.class, () -> createOrderUseCase.createOrder(order));

        verifyNoInteractions(restaurantPersistencePort, orderPersistencePort, dishPersistencePort);
    }

    @Test
    void createOrder_whenRestaurantDoesNotExist_throwsRestaurantNotFound() {
        Order order = order(List.of(new OrderDish(1L, 1)));
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(false);

        assertThrows(RestaurantNotFoundException.class, () -> createOrderUseCase.createOrder(order));

        verifyNoInteractions(orderPersistencePort, dishPersistencePort);
    }

    @Test
    void createOrder_whenCustomerHasOrderInProgress_throwsConflictWithoutSaving() {
        Order order = order(List.of(new OrderDish(1L, 1)));
        givenRestaurantExists();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(CUSTOMER_ID);
        when(orderPersistencePort.existsByCustomerIdAndStatusIn(CUSTOMER_ID, OrderStatus.inProgress()))
                .thenReturn(true);

        assertThrows(CustomerHasOrderInProgressException.class, () -> createOrderUseCase.createOrder(order));

        verify(orderPersistencePort, never()).saveOrder(any());
        verifyNoInteractions(traceabilityPort);
        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void createOrder_whenADishDoesNotExist_throwsInvalidOrderDishes() {
        Order order = order(List.of(new OrderDish(1L, 1), new OrderDish(2L, 1)));
        givenCustomerCanOrder();
        when(dishPersistencePort.findAllByIds(Set.of(1L, 2L))).thenReturn(List.of(dish(1L, RESTAURANT_ID, true)));

        assertThrows(InvalidOrderDishesException.class, () -> createOrderUseCase.createOrder(order));

        verify(orderPersistencePort, never()).saveOrder(any());
    }

    @Test
    void createOrder_whenADishBelongsToAnotherRestaurant_throwsInvalidOrderDishes() {
        Order order = order(List.of(new OrderDish(1L, 1)));
        givenCustomerCanOrder();
        when(dishPersistencePort.findAllByIds(Set.of(1L))).thenReturn(List.of(dish(1L, 99L, true)));

        assertThrows(InvalidOrderDishesException.class, () -> createOrderUseCase.createOrder(order));

        verify(orderPersistencePort, never()).saveOrder(any());
    }

    @Test
    void createOrder_whenADishIsDisabled_throwsInvalidOrderDishes() {
        Order order = order(List.of(new OrderDish(1L, 1)));
        givenCustomerCanOrder();
        when(dishPersistencePort.findAllByIds(Set.of(1L))).thenReturn(List.of(dish(1L, RESTAURANT_ID, false)));

        assertThrows(InvalidOrderDishesException.class, () -> createOrderUseCase.createOrder(order));

        verify(orderPersistencePort, never()).saveOrder(any());
    }

    private void givenRestaurantExists() {
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(true);
    }

    private void givenCustomerCanOrder() {
        givenRestaurantExists();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(CUSTOMER_ID);
        when(orderPersistencePort.existsByCustomerIdAndStatusIn(CUSTOMER_ID, OrderStatus.inProgress()))
                .thenReturn(false);
    }

    private Order order(List<OrderDish> dishes) {
        Order order = new Order();
        order.setRestaurantId(RESTAURANT_ID);
        order.setDishes(dishes);
        return order;
    }

    private Dish dish(Long id, Long restaurantId, boolean active) {
        return new Dish(id, "Plato " + id, 20000, "Descripción", "https://example.com/" + id + ".png",
                1L, restaurantId, active);
    }
}
