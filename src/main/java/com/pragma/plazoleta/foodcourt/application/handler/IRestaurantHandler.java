package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.RestaurantRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;

public interface IRestaurantHandler {

    RestaurantResponseDto createRestaurant(RestaurantRequestDto requestDto);

    PageResponseDto<RestaurantSummaryResponseDto> listRestaurants(int page, int size);
}
