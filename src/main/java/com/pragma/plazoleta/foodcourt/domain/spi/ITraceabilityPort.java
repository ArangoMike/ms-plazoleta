package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;

public interface ITraceabilityPort {
    void registerStatusChange(OrderStatusChange statusChange);
}