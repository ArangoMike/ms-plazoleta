package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;

public interface IOrderHandler {

    OrderResponseDto createOrder(OrderRequestDto requestDto);
}
