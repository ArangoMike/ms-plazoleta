package com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto;

public record CreateEmployeeClientRequestDto(
        String firstName,
        String lastName,
        String documentNumber,
        String phone,
        String email,
        String password) {
}