package com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto;

import java.time.LocalDateTime;

public record TraceClientRequestDto(
        Long orderId,
        Long customerId,
        Long restaurantId,
        Long employeeId,
        String previousStatus,
        String newStatus,
        LocalDateTime changedAt
) {
}