package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderDeliveryRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDetailResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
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

    @Operation(summary = "Listar los pedidos del restaurante filtrando por estado",
            description = "Solo un EMPLEADO. Devuelve, paginados, los pedidos del restaurante al que pertenece el "
                    + "empleado (se toma del token) que están en el estado indicado, del más antiguo al más "
                    + "reciente. Cada pedido incluye todos sus campos y sus platos con cantidades. Si no hay "
                    + "pedidos (o la página no existe) se devuelve una lista vacía.")
    @ApiResponse(responseCode = "200", description = "Página de pedidos (puede venir vacía)")
    @ApiResponse(responseCode = "400", description = "Estado ausente o inválido, o página o tamaño inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario no es empleado o no está asociado a un restaurante", content = @Content)
    @GetMapping
    public ResponseEntity<PageResponseDto<OrderDetailResponseDto>> listRestaurantOrders(
            @Parameter(description = "Estado de los pedidos a listar")
            @RequestParam OrderStatus status,
            @Parameter(description = "Número de página, empieza en 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de pedidos por página, entre 1 y 50")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderHandler.listRestaurantOrders(status, page, size));
    }

    @Operation(summary = "Asignarse a un pedido",
            description = "Solo un EMPLEADO, y únicamente sobre pedidos del restaurante al que pertenece. El pedido "
                    + "debe estar en estado PENDING y sin empleado asignado. Al asignarse, el pedido queda con el "
                    + "empleado autenticado y pasa a IN_PREPARATION. Si dos empleados intentan tomar el mismo "
                    + "pedido a la vez, solo uno lo consigue.")
    @ApiResponse(responseCode = "200", description = "Pedido asignado y en preparación")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es empleado, no está asociado a un restaurante o el pedido es de otro restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El pedido no está pendiente o ya fue asignado a otro empleado", content = @Content)
    @PatchMapping("/{orderId}/assignment")
    public ResponseEntity<OrderDetailResponseDto> assignOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderHandler.assignOrder(orderId));
    }

    @Operation(summary = "Marcar un pedido como listo",
            description = "Solo el EMPLEADO asignado al pedido. El pedido debe estar en IN_PREPARATION. Al marcarlo, "
                    + "pasa a READY, se genera un pin de seguridad y se envía por SMS al teléfono del cliente. El pin "
                    + "no se devuelve en la respuesta. Si el SMS no se puede enviar, el pedido sigue en preparación.")
    @ApiResponse(responseCode = "200", description = "Pedido listo y cliente notificado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es empleado o no es el empleado asignado al pedido", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El pedido no está en preparación", content = @Content)
    @ApiResponse(responseCode = "503", description = "No fue posible consultar al cliente o enviar el SMS", content = @Content)
    @PatchMapping("/{orderId}/ready")
    public ResponseEntity<OrderDetailResponseDto> markOrderReady(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderHandler.markOrderReady(orderId));
    }

    @Operation(summary = "Entregar un pedido",
            description = "Solo un EMPLEADO del restaurante al que pertenece el pedido. El pedido debe estar en READY "
                    + "y el empleado debe enviar el pin de seguridad que recibió el cliente por SMS. Si el pin no "
                    + "coincide, el pedido no cambia. Al entregarlo pasa a DELIVERED, el pin se elimina y el pedido "
                    + "ya no puede cambiar de estado.")
    @ApiResponse(responseCode = "200", description = "Pedido entregado")
    @ApiResponse(responseCode = "400", description = "Pin ausente, con formato inválido o que no coincide", content = @Content)
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es empleado, no está asociado a un restaurante o el pedido es de otro restaurante", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El pedido no está listo", content = @Content)
    @PatchMapping("/{orderId}/delivery")
    public ResponseEntity<OrderDetailResponseDto> deliverOrder(@PathVariable Long orderId,
                                                               @Valid @RequestBody OrderDeliveryRequestDto requestDto) {
        return ResponseEntity.ok(orderHandler.deliverOrder(orderId, requestDto));
    }

    @Operation(summary = "Cancelar un pedido",
            description = "Solo un CLIENTE, y únicamente sobre sus propios pedidos. Solo se pueden cancelar los "
                    + "pedidos en estado PENDING; al cancelarse quedan en CANCELLED y el cliente puede hacer otro "
                    + "pedido. Si el pedido está en otro estado se responde \"Lo sentimos, tu pedido ya está en "
                    + "preparación y no puede cancelarse\".")
    @ApiResponse(responseCode = "200", description = "Pedido cancelado")
    @ApiResponse(responseCode = "401", description = "Token ausente, inválido o expirado", content = @Content)
    @ApiResponse(responseCode = "403", description = "No es cliente o el pedido es de otro cliente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido inexistente", content = @Content)
    @ApiResponse(responseCode = "409", description = "El pedido ya no está pendiente", content = @Content)
    @PatchMapping("/{orderId}/cancellation")
    public ResponseEntity<OrderDetailResponseDto> cancelOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderHandler.cancelOrder(orderId));
    }
}
