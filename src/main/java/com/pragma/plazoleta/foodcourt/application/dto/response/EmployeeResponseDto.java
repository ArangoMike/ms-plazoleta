package com.pragma.plazoleta.foodcourt.application.dto.response;

public record EmployeeResponseDto(
        Long id,
        Long restaurantId,
        String firstName,
        String lastName,
        String documentNumber,
        String phone,
        String email) {
}