package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderHandlerTest {

    @Mock
    private ICreateOrderServicePort createOrderServicePort;
    @Mock
    private IOrderRequestMapper orderRequestMapper;
    @Mock
    private IOrderResponseMapper orderResponseMapper;
    @InjectMocks
    private OrderHandler orderHandler;

    @Test
    void createOrder_mapsRequestCallsUseCaseAndMapsResponse() {
        OrderRequestDto request = new OrderRequestDto(10L, List.of(new OrderDishRequestDto(1L, 2)));
        Order order = new Order();
        Order created = new Order();
        OrderResponseDto response = new OrderResponseDto(1L, 10L, "PENDING", LocalDateTime.of(2026, 12, 16, 15, 30),
                List.of(new OrderDishResponseDto(1L, 2)));
        when(orderRequestMapper.toOrder(request)).thenReturn(order);
        when(createOrderServicePort.createOrder(order)).thenReturn(created);
        when(orderResponseMapper.toResponse(created)).thenReturn(response);

        assertSame(response, orderHandler.createOrder(request));
    }
}
