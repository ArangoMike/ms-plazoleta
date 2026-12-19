package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OrderDeliveryRequestDto(
        @NotBlank(message = "El pin de seguridad es obligatorio")
        @Pattern(regexp = "^\\d{6}$", message = "El pin de seguridad debe tener 6 dígitos")
        String securityPin
) {
}
