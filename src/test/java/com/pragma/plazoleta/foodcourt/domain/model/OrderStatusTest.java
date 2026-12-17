package com.pragma.plazoleta.foodcourt.domain.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusTest {

    @Test
    void isInProgress_isTrueOnlyForPendingInPreparationAndReady() {
        assertTrue(OrderStatus.PENDING.isInProgress());
        assertTrue(OrderStatus.IN_PREPARATION.isInProgress());
        assertTrue(OrderStatus.READY.isInProgress());
        assertFalse(OrderStatus.DELIVERED.isInProgress());
        assertFalse(OrderStatus.CANCELLED.isInProgress());
    }

    @Test
    void inProgress_returnsTheInProgressStatuses() {
        assertEquals(Set.of(OrderStatus.PENDING, OrderStatus.IN_PREPARATION, OrderStatus.READY),
                OrderStatus.inProgress());
    }

    @Test
    void inProgress_returnsACopyThatCannotAlterTheRule() {
        OrderStatus.inProgress().clear();

        assertEquals(3, OrderStatus.inProgress().size());
    }
}
