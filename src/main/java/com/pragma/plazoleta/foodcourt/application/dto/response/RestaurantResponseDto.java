package com.pragma.plazoleta.foodcourt.application.dto.response;

public record RestaurantResponseDto (
        Long id,
        String name,
        String nit,
        String address,
        String phone,
        String logoUrl,
        Long ownerId) {
}
