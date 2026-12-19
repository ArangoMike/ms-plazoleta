package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDeliveryRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDetailResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;

public interface IOrderHandler {

    OrderResponseDto createOrder(OrderRequestDto requestDto);

    PageResponseDto<OrderDetailResponseDto> listRestaurantOrders(OrderStatus status, int page, int size);

    OrderDetailResponseDto assignOrder(Long orderId);

    OrderDetailResponseDto markOrderReady(Long orderId);

    OrderDetailResponseDto deliverOrder(Long orderId, OrderDeliveryRequestDto requestDto);

    OrderDetailResponseDto cancelOrder(Long orderId);
}
