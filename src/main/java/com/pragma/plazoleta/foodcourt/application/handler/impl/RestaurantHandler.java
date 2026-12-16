package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.RestaurantRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IRestaurantHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IRestaurantRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IRestaurantResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateRestaurantServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantsServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RestaurantHandler implements IRestaurantHandler {

    private final ICreateRestaurantServicePort createRestaurantServicePort;
    private final IListRestaurantsServicePort listRestaurantsServicePort;
    private final IRestaurantRequestMapper restaurantRequestMapper;
    private final IRestaurantResponseMapper restaurantResponseMapper;

    @Override
    public RestaurantResponseDto createRestaurant(RestaurantRequestDto requestDto) {
        Restaurant restaurant = restaurantRequestMapper.toRestaurant(requestDto);
        return restaurantResponseMapper.toResponse(
                createRestaurantServicePort.createRestaurant(restaurant));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<RestaurantSummaryResponseDto> listRestaurants(int page, int size) {
        PageResult<RestaurantSummaryResponseDto> result = listRestaurantsServicePort
                .listRestaurants(new Pagination(page, size))
                .map(restaurantResponseMapper::toSummaryResponse);
        return new PageResponseDto<>(result.content(), result.page(), result.size(),
                result.totalElements(), result.totalPages());
    }
}
