package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidSecurityPinException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotAssignedToEmployeeException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        Order order = new Order(99L, 1L, 10L, 5L, OrderStatus.READY, null, List.of(new OrderDish(1L, 1)), null);
        LocalDateTime now = LocalDateTime.of(2026, 12, 16, 15, 30);

        order.place(7L, now);

        assertNull(order.getId());
        assertNull(order.getEmployeeId());
        assertEquals(7L, order.getCustomerId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(now, order.getCreatedAt());
        assertEquals(10L, order.getRestaurantId());
    }

    @Test
    void belongsTo_comparesTheRestaurant() {
        Order order = orderWith(List.of(new OrderDish(1L, 1)));

        assertTrue(order.belongsTo(10L));
        assertFalse(order.belongsTo(11L));
        assertFalse(new Order().belongsTo(10L));
    }

    @Test
    void assignTo_withPendingUnassignedOrder_setsEmployeeAndMovesToInPreparation() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.PENDING, null, List.of(new OrderDish(1L, 1)), null);

        order.assignTo(15L);

        assertEquals(15L, order.getEmployeeId());
        assertEquals(OrderStatus.IN_PREPARATION, order.getStatus());
    }

    @Test
    void assignTo_whenAlreadyAssigned_throwsOrderAlreadyAssigned() {
        Order order = new Order(1L, 7L, 10L, 20L, OrderStatus.IN_PREPARATION, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderAlreadyAssignedException.class, () -> order.assignTo(15L));
        assertEquals(20L, order.getEmployeeId());
    }

    @Test
    void assignTo_whenNotPending_throwsOrderNotPending() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.CANCELLED, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderNotPendingException.class, () -> order.assignTo(15L));
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertNull(order.getEmployeeId());
    }

    @Test
    void markReady_whenAssignedEmployeeAndInPreparation_movesToReadyWithPin() {
        Order order = new Order(1L, 7L, 10L, 15L, OrderStatus.IN_PREPARATION, null, List.of(new OrderDish(1L, 1)), null);

        order.markReady(15L, "482913");

        assertEquals(OrderStatus.READY, order.getStatus());
        assertEquals("482913", order.getSecurityPin());
    }

    @Test
    void markReady_byAnotherEmployee_throwsOrderNotAssignedToEmployee() {
        Order order = new Order(1L, 7L, 10L, 15L, OrderStatus.IN_PREPARATION, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderNotAssignedToEmployeeException.class, () -> order.markReady(16L, "482913"));
        assertEquals(OrderStatus.IN_PREPARATION, order.getStatus());
        assertNull(order.getSecurityPin());
    }

    @Test
    void markReady_whenNobodyIsAssigned_throwsOrderNotAssignedToEmployee() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.PENDING, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderNotAssignedToEmployeeException.class, () -> order.markReady(15L, "482913"));
    }

    @Test
    void markReady_whenNotInPreparation_throwsOrderNotInPreparation() {
        Order order = new Order(1L, 7L, 10L, 15L, OrderStatus.READY, null, List.of(new OrderDish(1L, 1)), "111111");

        assertThrows(OrderNotInPreparationException.class, () -> order.markReady(15L, "482913"));
        assertEquals("111111", order.getSecurityPin());
    }

    @Test
    void deliver_whenReadyAndPinMatches_movesToDeliveredAndClearsPin() {
        Order order = readyOrder();

        order.deliver("482913");

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertNull(order.getSecurityPin());
    }

    @Test
    void deliver_whenPinDoesNotMatch_throwsInvalidSecurityPinAndKeepsOrderReady() {
        Order order = readyOrder();

        assertThrows(InvalidSecurityPinException.class, () -> order.deliver("000000"));
        assertThrows(InvalidSecurityPinException.class, () -> order.deliver(null));
        assertEquals(OrderStatus.READY, order.getStatus());
        assertEquals("482913", order.getSecurityPin());
    }

    @Test
    void deliver_whenNotReady_throwsOrderNotReady() {
        Order order = new Order(1L, 7L, 10L, 15L, OrderStatus.IN_PREPARATION, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderNotReadyException.class, () -> order.deliver("482913"));
    }

    @Test
    void deliver_whenAlreadyDelivered_cannotChangeAgain() {
        Order order = readyOrder();
        order.deliver("482913");

        assertThrows(OrderNotReadyException.class, () -> order.deliver("482913"));
        assertThrows(OrderAlreadyAssignedException.class, () -> order.assignTo(16L));
        assertThrows(OrderNotInPreparationException.class, () -> order.markReady(15L, "111111"));
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void cancel_whenOwnPendingOrder_movesToCancelled() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.PENDING, null, List.of(new OrderDish(1L, 1)), null);

        order.cancel(7L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancel_byAnotherCustomer_throwsOrderNotFromCustomer() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.PENDING, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderNotFromCustomerException.class, () -> order.cancel(8L));
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void cancel_whenNotPending_throwsOrderCannotBeCancelled() {
        Order order = new Order(1L, 7L, 10L, 15L, OrderStatus.IN_PREPARATION, null, List.of(new OrderDish(1L, 1)), null);

        assertThrows(OrderCannotBeCancelledException.class, () -> order.cancel(7L));
        assertEquals(OrderStatus.IN_PREPARATION, order.getStatus());
    }

    @Test
    void cancel_whenAlreadyCancelled_cannotBeAssigned() {
        Order order = new Order(1L, 7L, 10L, null, OrderStatus.PENDING, null, List.of(new OrderDish(1L, 1)), null);
        order.cancel(7L);

        assertThrows(OrderNotPendingException.class, () -> order.assignTo(15L));
        assertThrows(OrderCannotBeCancelledException.class, () -> order.cancel(7L));
    }

    private Order readyOrder() {
        return new Order(1L, 7L, 10L, 15L, OrderStatus.READY, null, List.of(new OrderDish(1L, 1)), "482913");
    }

    private Order orderWith(List<OrderDish> dishes) {
        Order order = new Order();
        order.setRestaurantId(10L);
        order.setDishes(dishes);
        return order;
    }
}
