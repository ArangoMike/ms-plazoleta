package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Order;

public interface ICreateOrderServicePort {

    Order createOrder(Order order);
}
