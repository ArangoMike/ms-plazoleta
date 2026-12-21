package com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto;

import java.time.Instant;

public record TraceClientRequestDto(
        Long orderId,
        Long customerId,
        Long restaurantId,
        Long ownerId,
        Long employeeId,
        String previousStatus,
        String newStatus,
        Instant changedAt
) {
}