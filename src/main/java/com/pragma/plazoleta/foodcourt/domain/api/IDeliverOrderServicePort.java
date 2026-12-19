package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Order;

public interface IDeliverOrderServicePort {
    Order deliverOrder(Long orderId, String securityPin);
}