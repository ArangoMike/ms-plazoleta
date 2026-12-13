package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;

public interface IDishHandler {

    DishResponseDto createDish(Long restaurantId, DishRequestDto requestDto);
}