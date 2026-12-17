package com.pragma.plazoleta.foodcourt.application.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailResponseDto(
        Long id,
        Long customerId,
        Long restaurantId,
        Long employeeId,
        String status,
        LocalDateTime createdAt,
        List<OrderDishResponseDto> dishes) {
}