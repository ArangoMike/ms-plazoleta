package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DishHandler implements IDishHandler {

    private final ICreateDishServicePort createDishServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;

    @Override
    @Transactional
    public DishResponseDto createDish(Long restaurantId, DishRequestDto requestDto) {
        Dish dish = dishRequestMapper.toDish(requestDto, restaurantId);
        return dishResponseMapper.toResponse(createDishServicePort.createDish(dish));
    }
}