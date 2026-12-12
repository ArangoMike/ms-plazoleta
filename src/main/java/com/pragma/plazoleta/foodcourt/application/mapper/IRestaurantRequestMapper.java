package com.pragma.plazoleta.foodcourt.application.mapper;

import com.pragma.plazoleta.foodcourt.application.dto.request.RestaurantRequestDto;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantRequestMapper {
    Restaurant toRestaurant(RestaurantRequestDto dto);
}
