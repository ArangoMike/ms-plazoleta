package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.EmployeeRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.EmployeeResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IEmployeeHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/employees")
@RequiredArgsConstructor
public class EmployeeRestController {

    private final IEmployeeHandler employeeHandler;

    @Operation(summary = "Crear la cuenta de un empleado del restaurante",
            description = "Solo un PROPIETARIO, y únicamente para un restaurante que le pertenezca. "
                    + "El rol EMPLEADO lo asigna el sistema; no se recibe en la petición. "
                    + "La cuenta se crea en el microservicio de Usuarios y la asociación "
                    + "empleado-restaurante se guarda en Plazoleta.")
    @ApiResponse(responseCode = "201", description = "Empleado creado y asociado al restaurante")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es propietario o no es dueño del restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El correo o el documento ya están registrados", content = @Content)
    @ApiResponse(responseCode = "503", description = "El servicio de usuarios no está disponible", content = @Content)
    @PostMapping
    public ResponseEntity<EmployeeResponseDto> createEmployee(@PathVariable Long restaurantId,
                                                              @Valid @RequestBody EmployeeRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeHandler.createEmployee(restaurantId, requestDto));
    }
}