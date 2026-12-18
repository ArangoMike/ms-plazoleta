package com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserClientResponseDto(
        Long id,
        String phone,
        String role) {
}