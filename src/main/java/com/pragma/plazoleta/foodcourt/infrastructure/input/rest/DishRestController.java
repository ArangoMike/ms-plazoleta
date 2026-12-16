package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.DishRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishStatusRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.DishUpdateRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.DishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.MenuDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "Crear un plato en el menú de un restaurante",
            description = "Solo un PROPIETARIO, y únicamente en un restaurante que le pertenezca.")
    @ApiResponse(responseCode = "201", description = "Plato creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o categoría inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es propietario o no es dueño del restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "Ya existe un plato con ese nombre en el restaurante", content = @Content)
    @PostMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<DishResponseDto> createDish(@PathVariable Long restaurantId,
                                                      @Valid @RequestBody DishRequestDto dishRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dishHandler.createDish(restaurantId, dishRequestDto));
    }

    @Operation(summary = "Listar los platos de un restaurante",
            description = "Solo un CLIENTE. Devuelve los platos activos del restaurante, paginados y ordenados por "
                    + "categoría y luego por nombre. Se puede filtrar por categoría con categoryId. Si el "
                    + "restaurante no tiene platos (o la página no existe) se devuelve una lista vacía.")
    @ApiResponse(responseCode = "200", description = "Página de platos (puede venir vacía)")
    @ApiResponse(responseCode = "400", description = "Página, tamaño o parámetros inválidos, o categoría inexistente", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es cliente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @GetMapping("/restaurants/{restaurantId}/dishes")
    public ResponseEntity<PageResponseDto<MenuDishResponseDto>> listRestaurantDishes(
            @PathVariable Long restaurantId,
            @Parameter(description = "Id de la categoría por la que filtrar (opcional)")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Número de página, empieza en 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de platos por página, entre 1 y 50")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(dishHandler.listRestaurantDishes(restaurantId, categoryId, page, size));
    }

    @Operation(summary = "Modificar el precio y/o la descripción de un plato",
            description = "Solo el PROPIETARIO del restaurante del plato. Solo se pueden modificar precio y "
                    + "descripción. Cualquier otro campo en el cuerpo se rechaza con 400. Los campos que no se "
                    + "envían conservan su valor actual.")
    @ApiResponse(responseCode = "200", description = "Plato modificado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, cuerpo vacío o campos no modificables", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es propietario o no es dueño del restaurante del plato", content = @Content)
    @ApiResponse(responseCode = "404", description = "Plato inexistente", content = @Content)
    @PatchMapping("/dishes/{dishId}")
    public ResponseEntity<DishResponseDto> updateDish(@PathVariable Long dishId,
                                                      @Valid @RequestBody DishUpdateRequestDto dishUpdateRequestDto) {
        return ResponseEntity.ok(dishHandler.updateDish(dishId, dishUpdateRequestDto));
    }

    @Operation(summary = "Habilitar o deshabilitar un plato",
            description = "Solo el PROPIETARIO del restaurante del plato. Un plato deshabilitado deja de "
                    + "mostrarse a los clientes, pero no se elimina. La operación es idempotente: si el plato "
                    + "ya está en el estado solicitado, se responde 200 sin cambios.")
    @ApiResponse(responseCode = "200", description = "Estado del plato actualizado")
    @ApiResponse(responseCode = "400", description = "Falta el campo active o el cuerpo es inválido", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es propietario o no es dueño del restaurante del plato", content = @Content)
    @ApiResponse(responseCode = "404", description = "Plato inexistente", content = @Content)
    @PatchMapping("/dishes/{dishId}/status")
    public ResponseEntity<DishResponseDto> changeDishStatus(@PathVariable Long dishId,
                                                            @Valid @RequestBody DishStatusRequestDto dishStatusRequestDto) {
        return ResponseEntity.ok(dishHandler.changeDishStatus(dishId, dishStatusRequestDto));
    }
}