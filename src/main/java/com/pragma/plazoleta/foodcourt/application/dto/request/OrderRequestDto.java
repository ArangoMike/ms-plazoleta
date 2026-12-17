package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record OrderRequestDto(
        @NotNull(message = "El restaurante es obligatorio")
        @Positive(message = "El id del restaurante debe ser positivo")
        Long restaurantId,

        @NotEmpty(message = "El pedido debe tener al menos un plato")
        List<@NotNull(message = "El plato no puede ser nulo") @Valid OrderDishRequestDto> dishes
) {}
