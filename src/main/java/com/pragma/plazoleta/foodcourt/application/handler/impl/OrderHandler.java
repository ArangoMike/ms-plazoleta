package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderHandler implements IOrderHandler {

    private final ICreateOrderServicePort createOrderServicePort;
    private final IOrderRequestMapper orderRequestMapper;
    private final IOrderResponseMapper orderResponseMapper;

    @Override
    @Transactional
    public OrderResponseDto createOrder(OrderRequestDto requestDto) {
        return orderResponseMapper.toResponse(
                createOrderServicePort.createOrder(orderRequestMapper.toOrder(requestDto)));
    }
}
