package com.pragma.plazoleta.foodcourt.application.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DishUpdateRequestDto(
        @Positive(message = "El precio debe ser un número entero mayor a 0")
        Integer price,

        @Pattern(regexp = "(?s).*\\S.*", message = "La descripción no puede estar vacía")
        @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
        String description
) {
    @JsonIgnore
    @AssertTrue(message = "Debe enviar al menos el precio o la descripción a modificar")
    public boolean isAnyFieldPresent() {
        return price != null || description != null;
    }
}