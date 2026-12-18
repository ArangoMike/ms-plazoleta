package com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto;

public record SmsClientRequestDto(
        String phoneNumber,
        String message) {
}
