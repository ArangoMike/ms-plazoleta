package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
@RequestMapping("/api/v1/restaurants/{restaurantId}/dishes")
@RequiredArgsConstructor
public class DishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "Crear un plato en el menú de un restaurante")
    @Parameter(name = "X-User-Id", in = ParameterIn.HEADER, required = true,
            description = "Id del usuario que hace la petición (temporal hasta la HU5)")
    @ApiResponse(responseCode = "201", description = "Plato creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "No se pudo identificar al usuario", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es el propietario del restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "Ya existe un plato con ese nombre en el restaurante", content = @Content)
    @PostMapping
    public ResponseEntity<DishResponseDto> createDish(@PathVariable Long restaurantId,
                                                      @Valid @RequestBody DishRequestDto dishRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dishHandler.createDish(restaurantId, dishRequestDto));
    }
}