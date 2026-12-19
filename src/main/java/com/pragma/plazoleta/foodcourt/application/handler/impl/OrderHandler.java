package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDeliveryRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDetailResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IOrderResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.IAssignOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICancelOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IDeliverOrderServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantOrdersServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IMarkOrderReadyServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderHandler implements IOrderHandler {

    private final ICreateOrderServicePort createOrderServicePort;
    private final IListRestaurantOrdersServicePort listRestaurantOrdersServicePort;
    private final IAssignOrderServicePort assignOrderServicePort;
    private final IMarkOrderReadyServicePort markOrderReadyServicePort;
    private final IDeliverOrderServicePort deliverOrderServicePort;
    private final ICancelOrderServicePort cancelOrderServicePort;
    private final IOrderRequestMapper orderRequestMapper;
    private final IOrderResponseMapper orderResponseMapper;

    @Override
    @Transactional
    public OrderResponseDto createOrder(OrderRequestDto requestDto) {
        return orderResponseMapper.toResponse(
                createOrderServicePort.createOrder(orderRequestMapper.toOrder(requestDto)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<OrderDetailResponseDto> listRestaurantOrders(OrderStatus status, int page, int size) {
        PageResult<OrderDetailResponseDto> result = listRestaurantOrdersServicePort
                .listRestaurantOrders(status, new Pagination(page, size))
                .map(orderResponseMapper::toDetailResponse);
        return new PageResponseDto<>(result.content(), result.page(), result.size(),
                result.totalElements(), result.totalPages());
    }

    @Override
    @Transactional
    public OrderDetailResponseDto assignOrder(Long orderId) {
        return orderResponseMapper.toDetailResponse(assignOrderServicePort.assignOrder(orderId));
    }

    @Override
    @Transactional
    public OrderDetailResponseDto markOrderReady(Long orderId) {
        return orderResponseMapper.toDetailResponse(markOrderReadyServicePort.markOrderReady(orderId));
    }

    @Override
    @Transactional
    public OrderDetailResponseDto deliverOrder(Long orderId, OrderDeliveryRequestDto requestDto) {
        return orderResponseMapper.toDetailResponse(
                deliverOrderServicePort.deliverOrder(orderId, requestDto.securityPin()));
    }

    @Override
    @Transactional
    public OrderDetailResponseDto cancelOrder(Long orderId) {
        return orderResponseMapper.toDetailResponse(cancelOrderServicePort.cancelOrder(orderId));
    }
}
