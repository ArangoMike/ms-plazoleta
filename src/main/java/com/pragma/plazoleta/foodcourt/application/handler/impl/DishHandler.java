package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishStatusRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.MenuDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.IChangeDishStatusServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantDishesServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DishHandler implements IDishHandler {

    private final ICreateDishServicePort createDishServicePort;
    private final IUpdateDishServicePort updateDishServicePort;
    private final IChangeDishStatusServicePort changeDishStatusServicePort;
    private final IListRestaurantDishesServicePort listRestaurantDishesServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;

    @Override
    @Transactional
    public DishResponseDto createDish(Long restaurantId, DishRequestDto requestDto) {
        Dish dish = dishRequestMapper.toDish(requestDto, restaurantId);
        return dishResponseMapper.toResponse(createDishServicePort.createDish(dish));
    }

    @Override
    @Transactional
    public DishResponseDto updateDish(Long dishId, DishUpdateRequestDto requestDto) {
        DishUpdate update = dishRequestMapper.toDishUpdate(requestDto);
        return dishResponseMapper.toResponse(updateDishServicePort.updateDish(dishId, update));
    }

    @Override
    @Transactional
    public DishResponseDto changeDishStatus(Long dishId, DishStatusRequestDto requestDto) {
        return dishResponseMapper.toResponse(
                changeDishStatusServicePort.changeDishStatus(dishId, requestDto.active()));
    }

    @Override
    public PageResponseDto<MenuDishResponseDto> listRestaurantDishes(Long restaurantId, Long categoryId,
                                                                    int page, int size) {
        PageResult<MenuDishResponseDto> result = listRestaurantDishesServicePort
                .listRestaurantDishes(restaurantId, categoryId, new Pagination(page, size))
                .map(dishResponseMapper::toMenuResponse);
        return new PageResponseDto<>(result.content(), result.page(), result.size(),
                result.totalElements(), result.totalPages());
    }
}