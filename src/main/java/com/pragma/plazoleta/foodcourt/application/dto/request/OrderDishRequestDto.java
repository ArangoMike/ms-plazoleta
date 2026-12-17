package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderDishRequestDto(
        @NotNull(message = "El plato es obligatorio")
        @Positive(message = "El id del plato debe ser positivo")
        Long dishId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer quantity
) {}
