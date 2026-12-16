package com.pragma.plazoleta.foodcourt.application.mapper;

import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantResponseMapper {
    RestaurantResponseDto toResponse(Restaurant restaurant);

    RestaurantSummaryResponseDto toSummaryResponse(Restaurant restaurant);
}
