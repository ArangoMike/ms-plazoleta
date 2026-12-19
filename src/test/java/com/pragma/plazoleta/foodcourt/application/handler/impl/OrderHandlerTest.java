package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDeliveryRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDetailResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.IAssignOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICancelOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantOrdersServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IDeliverOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IMarkOrderReadyServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderHandlerTest {

    @Mock
    private ICreateOrderServicePort createOrderServicePort;
    @Mock
    private IListRestaurantOrdersServicePort listRestaurantOrdersServicePort;
    @Mock
    private IAssignOrderServicePort assignOrderServicePort;
    @Mock
    private IMarkOrderReadyServicePort markOrderReadyServicePort;
    @Mock
    private IDeliverOrderServicePort deliverOrderServicePort;
    @Mock
    private ICancelOrderServicePort cancelOrderServicePort;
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

    @Test
    void listRestaurantOrders_callsUseCaseWithPaginationAndMapsEachOrder() {
        Order order = new Order();
        OrderDetailResponseDto detail = new OrderDetailResponseDto(1L, 7L, 10L, null, "PENDING",
                LocalDateTime.of(2026, 12, 17, 12, 0), List.of(new OrderDishResponseDto(3L, 2)));
        when(listRestaurantOrdersServicePort.listRestaurantOrders(OrderStatus.PENDING, new Pagination(1, 5)))
                .thenReturn(new PageResult<>(List.of(order), 1, 5, 6, 2));
        when(orderResponseMapper.toDetailResponse(order)).thenReturn(detail);

        PageResponseDto<OrderDetailResponseDto> result = orderHandler.listRestaurantOrders(OrderStatus.PENDING, 1, 5);

        assertEquals(List.of(detail), result.content());
        assertEquals(1, result.page());
        assertEquals(5, result.size());
        assertEquals(6, result.totalElements());
        assertEquals(2, result.totalPages());
    }

    @Test
    void assignOrder_callsUseCaseAndMapsTheAssignedOrder() {
        Order assigned = new Order();
        OrderDetailResponseDto detail = new OrderDetailResponseDto(1L, 7L, 10L, 15L, "IN_PREPARATION",
                LocalDateTime.of(2026, 12, 17, 12, 0), List.of(new OrderDishResponseDto(3L, 2)));
        when(assignOrderServicePort.assignOrder(1L)).thenReturn(assigned);
        when(orderResponseMapper.toDetailResponse(assigned)).thenReturn(detail);

        assertSame(detail, orderHandler.assignOrder(1L));
    }

    @Test
    void markOrderReady_callsUseCaseAndMapsTheReadyOrder() {
        Order ready = new Order();
        OrderDetailResponseDto detail = new OrderDetailResponseDto(1L, 7L, 10L, 15L, "READY",
                LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2)));
        when(markOrderReadyServicePort.markOrderReady(1L)).thenReturn(ready);
        when(orderResponseMapper.toDetailResponse(ready)).thenReturn(detail);

        assertSame(detail, orderHandler.markOrderReady(1L));
    }

    @Test
    void deliverOrder_passesThePinToTheUseCaseAndMapsTheDeliveredOrder() {
        Order delivered = new Order();
        OrderDetailResponseDto detail = new OrderDetailResponseDto(1L, 7L, 10L, 15L, "DELIVERED",
                LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2)));
        when(deliverOrderServicePort.deliverOrder(1L, "482913")).thenReturn(delivered);
        when(orderResponseMapper.toDetailResponse(delivered)).thenReturn(detail);

        assertSame(detail, orderHandler.deliverOrder(1L, new OrderDeliveryRequestDto("482913")));
    }

    @Test
    void cancelOrder_callsUseCaseAndMapsTheCancelledOrder() {
        Order cancelled = new Order();
        OrderDetailResponseDto detail = new OrderDetailResponseDto(1L, 7L, 10L, null, "CANCELLED",
                LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2)));
        when(cancelOrderServicePort.cancelOrder(1L)).thenReturn(cancelled);
        when(orderResponseMapper.toDetailResponse(cancelled)).thenReturn(detail);

        assertSame(detail, orderHandler.cancelOrder(1L));
    }
}
