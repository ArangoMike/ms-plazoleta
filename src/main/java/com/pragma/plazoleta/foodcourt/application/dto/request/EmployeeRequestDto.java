package com.pragma.plazoleta.foodcourt.application.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployeeRequestDto(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre debe tener máximo 50 caracteres")
        String firstName,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 50, message = "El apellido debe tener máximo 50 caracteres")
        String lastName,

        @NotBlank(message = "El documento de identidad es obligatorio")
        @Pattern(regexp = "^\\d{1,20}$",
                message = "El documento de identidad debe ser numérico y tener máximo 20 dígitos")
        String documentNumber,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "^(?=.{1,13}$)\\+?\\d+$",
                message = "El celular debe tener máximo 13 caracteres y puede iniciar con +")
        String phone,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 100, message = "El correo debe tener máximo 100 caracteres")
        String email,

        @NotBlank(message = "La clave es obligatoria")
        String password
) {}