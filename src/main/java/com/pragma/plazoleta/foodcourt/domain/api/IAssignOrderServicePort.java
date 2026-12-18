package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Order;

public interface IAssignOrderServicePort {

    Order assignOrder(Long orderId);
}
