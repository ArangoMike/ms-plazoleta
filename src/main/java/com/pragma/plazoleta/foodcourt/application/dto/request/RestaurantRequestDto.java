package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

public record RestaurantRequestDto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        @Pattern(regexp = ".*\\p{L}.*", message = "El nombre no puede contener solo números")
        String name,

        @NotBlank(message = "El NIT es obligatorio")
        @Pattern(regexp = "^\\d{1,20}$", message = "El NIT debe ser numérico (máximo 20 dígitos)")
        String nit,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 200, message = "La dirección no puede superar 200 caracteres")
        String address,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^(?=.{1,13}$)\\+?\\d+$",
                message = "El teléfono debe ser numérico, máximo 13 caracteres y puede iniciar con +")
        String phone,

        @NotBlank(message = "La URL del logo es obligatoria")
        @URL(message = "La URL del logo no es válida")
        @Size(max = 500, message = "La URL del logo no puede superar 500 caracteres")
        String logoUrl,

        @NotNull(message = "El id del propietario es obligatorio")
        @Positive(message = "El id del propietario debe ser positivo")
        Long ownerId
) {}