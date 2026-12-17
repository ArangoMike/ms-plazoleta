package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    @Test
    void validateDishes_withValidDishes_doesNotThrow() {
        Order order = orderWith(List.of(new OrderDish(1L, 1), new OrderDish(2L, 3)));

        assertDoesNotThrow(order::validateDishes);
    }

    @Test
    void validateDishes_withNullOrEmptyList_throwsEmptyOrder() {
        Order withoutList = orderWith(null);
        Order withEmptyList = orderWith(List.of());

        assertThrows(EmptyOrderException.class, withoutList::validateDishes);
        assertThrows(EmptyOrderException.class, withEmptyList::validateDishes);
    }

    @Test
    void validateDishes_withZeroOrNullQuantity_throwsInvalidOrderQuantity() {
        Order withZero = orderWith(List.of(new OrderDish(1L, 1), new OrderDish(2L, 0)));
        Order withNull = orderWith(List.of(new OrderDish(1L, null)));

        assertThrows(InvalidOrderQuantityException.class, withZero::validateDishes);
        assertThrows(InvalidOrderQuantityException.class, withNull::validateDishes);
    }

    @Test
    void validateDishes_withTheSameDishTwice_throwsRepeatedOrderDish() {
        Order order = orderWith(List.of(new OrderDish(1L, 1), new OrderDish(1L, 2)));

        assertThrows(RepeatedOrderDishException.class, order::validateDishes);
    }

    @Test
    void dishIds_returnsTheIdsOfTheDishes() {
        assertEquals(Set.of(1L, 2L), orderWith(List.of(new OrderDish(1L, 1), new OrderDish(2L, 2))).dishIds());
    }

    @Test
    void place_setsCustomerPendingStatusAndCreationTimeAndClearsIdAndEmployee() {
        Order order = new Order(99L, 1L, 10L, 5L, OrderStatus.READY, null, List.of(new OrderDish(1L, 1)));
        LocalDateTime now = LocalDateTime.of(2026, 12, 16, 15, 30);

        order.place(7L, now);

        assertNull(order.getId());
        assertNull(order.getEmployeeId());
        assertEquals(7L, order.getCustomerId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(now, order.getCreatedAt());
        assertEquals(10L, order.getRestaurantId());
    }

    private Order orderWith(List<OrderDish> dishes) {
        Order order = new Order();
        order.setRestaurantId(10L);
        order.setDishes(dishes);
        return order;
    }
}
