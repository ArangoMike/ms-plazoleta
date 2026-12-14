package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DishRestController {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ID_HEADER_DESCRIPTION =
            "Id del usuario que hace la petición (temporal hasta la HU5)";
    private final IDishHandler dishHandler;

    @Operation(summary = "Crear un plato en el menú de un restaurante")
    @Parameter(name = USER_ID_HEADER, in = ParameterIn.HEADER, required = true,
            description = USER_ID_HEADER_DESCRIPTION)
    @ApiResponse(responseCode = "201", description = "Plato creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "No se pudo identificar al usuario", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es el propietario del restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "Ya existe un plato con ese nombre en el restaurante", content = @Content)
    @PostMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<DishResponseDto> createDish(@PathVariable Long restaurantId,
                                                      @Valid @RequestBody DishRequestDto dishRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dishHandler.createDish(restaurantId, dishRequestDto));
    }

    @Operation(summary = "Modificar el precio y/o la descripción de un plato",
            description = "Solo se pueden modificar precio y descripción. Cualquier otro campo en el cuerpo "
                    + "se rechaza con 400. Los campos que no se envían conservan su valor actual.")
    @Parameter(name = USER_ID_HEADER, in = ParameterIn.HEADER, required = true,
            description = USER_ID_HEADER_DESCRIPTION)
    @ApiResponse(responseCode = "200", description = "Plato modificado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, cuerpo vacío o campos no modificables", content = @Content)
    @ApiResponse(responseCode = "401", description = "No se pudo identificar al usuario", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es el propietario del restaurante del plato", content = @Content)
    @ApiResponse(responseCode = "404", description = "Plato inexistente", content = @Content)
    @PatchMapping("/dishes/{dishId}")
    public ResponseEntity<DishResponseDto> updateDish(@PathVariable Long dishId,
                                                      @Valid @RequestBody DishUpdateRequestDto dishUpdateRequestDto) {
        return ResponseEntity.ok(dishHandler.updateDish(dishId, dishUpdateRequestDto));
    }
}