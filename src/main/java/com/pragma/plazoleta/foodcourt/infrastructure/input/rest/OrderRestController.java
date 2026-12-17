package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final IOrderHandler orderHandler;

    @Operation(summary = "Realizar un pedido",
            description = "Solo un CLIENTE. El pedido se hace a un único restaurante, con platos habilitados de ese "
                    + "restaurante y una cantidad mayor a 0 por plato. El cliente se toma del token. Si el cliente "
                    + "ya tiene un pedido pendiente, en preparación o listo, no puede hacer otro. El pedido se crea "
                    + "en estado PENDING.")
    @ApiResponse(responseCode = "201", description = "Pedido creado en estado PENDING")
    @ApiResponse(responseCode = "400", description = "Datos inválidos, platos repetidos, o platos inexistentes, deshabilitados o de otro restaurante", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es cliente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Restaurante inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El cliente ya tiene un pedido en proceso", content = @Content)
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody OrderRequestDto orderRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderHandler.createOrder(orderRequestDto));
    }
}
