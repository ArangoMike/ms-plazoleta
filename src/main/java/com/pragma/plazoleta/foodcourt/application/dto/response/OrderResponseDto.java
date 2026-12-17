package com.pragma.plazoleta.foodcourt.application.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDto(
        Long id,
        Long restaurantId,
        String status,
        LocalDateTime createdAt,
        List<OrderDishResponseDto> dishes) {
}
