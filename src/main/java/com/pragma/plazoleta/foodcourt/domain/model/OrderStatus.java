package com.pragma.plazoleta.foodcourt.domain.model;

import java.util.EnumSet;
import java.util.Set;

public enum OrderStatus {
    PENDING,
    IN_PREPARATION,
    READY,
    DELIVERED,
    CANCELLED;

    private static final Set<OrderStatus> IN_PROGRESS = EnumSet.of(PENDING, IN_PREPARATION, READY);

    public boolean isInProgress() {
        return IN_PROGRESS.contains(this);
    }

    public static Set<OrderStatus> inProgress() {
        return EnumSet.copyOf(IN_PROGRESS);
    }
}
