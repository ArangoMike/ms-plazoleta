package com.pragma.plazoleta.foodcourt.application.mapper;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishRequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "restaurantId", source = "restaurantId")
    Dish toDish(DishRequestDto dto, Long restaurantId);

    DishUpdate toDishUpdate(DishUpdateRequestDto dto);
}