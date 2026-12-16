package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishStatusRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;

public interface IDishHandler {

    DishResponseDto createDish(Long restaurantId, DishRequestDto requestDto);

    DishResponseDto updateDish(Long dishId, DishUpdateRequestDto requestDto);

    DishResponseDto changeDishStatus(Long dishId, DishStatusRequestDto requestDto);
}
