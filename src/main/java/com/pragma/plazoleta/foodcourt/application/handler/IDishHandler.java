package com.pragma.plazoleta.foodcourt.application.handler;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishStatusRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.MenuDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;

public interface IDishHandler {

    DishResponseDto createDish(Long restaurantId, DishRequestDto requestDto);

    DishResponseDto updateDish(Long dishId, DishUpdateRequestDto requestDto);

    DishResponseDto changeDishStatus(Long dishId, DishStatusRequestDto requestDto);

    PageResponseDto<MenuDishResponseDto> listRestaurantDishes(Long restaurantId, Long categoryId, int page, int size);
}
