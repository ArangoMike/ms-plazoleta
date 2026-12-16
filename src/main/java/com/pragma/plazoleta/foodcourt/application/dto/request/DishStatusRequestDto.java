package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.constraints.NotNull;

public record DishStatusRequestDto(
        @NotNull(message = "Debe indicar si el plato queda activo (true) o inactivo (false)")
        Boolean active
) {
}
