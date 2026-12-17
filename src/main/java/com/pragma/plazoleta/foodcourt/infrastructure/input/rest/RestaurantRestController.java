package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.RestaurantRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IRestaurantHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantRestController {

    private final IRestaurantHandler restaurantHandler;

    @Operation(summary = "Crear un restaurante",
            description = "Solo un ADMINISTRADOR. El ownerId debe pertenecer a un usuario con rol PROPIETARIO.")
    @ApiResponse(responseCode = "201", description = "Restaurante creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o usuario no propietario", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es administrador", content = @Content)
    @ApiResponse(responseCode = "409", description = "NIT duplicado", content = @Content)
    @ApiResponse(responseCode = "503", description = "Usuarios caído", content = @Content)
    @PostMapping
    public ResponseEntity<RestaurantResponseDto> createRestaurant(
            @Valid @RequestBody RestaurantRequestDto restaurantRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantHandler.createRestaurant(restaurantRequestDto));
    }

    @Operation(summary = "Listar los restaurantes",
            description = "Solo un CLIENTE. Devuelve los restaurantes ordenados alfabéticamente por nombre, "
                    + "paginados. De cada restaurante se devuelve id, nombre y URL del logo. Si no hay "
                    + "restaurantes (o la página no existe) se devuelve una lista vacía.")
    @ApiResponse(responseCode = "200", description = "Página de restaurantes (puede venir vacía)")
    @ApiResponse(responseCode = "400", description = "Página o tamaño de página inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es cliente", content = @Content)
    @GetMapping
    public ResponseEntity<PageResponseDto<RestaurantSummaryResponseDto>> listRestaurants(
            @Parameter(description = "Número de página, empieza en 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de restaurantes por página, entre 1 y 50")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(restaurantHandler.listRestaurants(page, size));
    }
}