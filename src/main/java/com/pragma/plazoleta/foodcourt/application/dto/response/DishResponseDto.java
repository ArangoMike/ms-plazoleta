package com.pragma.plazoleta.foodcourt.application.dto.response;

public record DishResponseDto(
        Long id,
        String name,
        Integer price,
        String description,
        String imageUrl,
        Long categoryId,
        Long restaurantId,
        Boolean active) {
}