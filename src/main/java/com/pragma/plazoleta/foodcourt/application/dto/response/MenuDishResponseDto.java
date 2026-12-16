package com.pragma.plazoleta.foodcourt.application.dto.response;

public record MenuDishResponseDto(
        Long id,
        String name,
        String description,
        Integer price,
        String imageUrl,
        CategorySummaryResponseDto category) {
}
