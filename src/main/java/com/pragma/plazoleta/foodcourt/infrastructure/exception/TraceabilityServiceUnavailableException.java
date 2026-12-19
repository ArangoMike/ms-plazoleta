package com.pragma.plazoleta.foodcourt.infrastructure.exception;

public class TraceabilityServiceUnavailableException extends RuntimeException {
    public TraceabilityServiceUnavailableException(Throwable cause) {
        super("No fue posible registrar la trazabilidad del pedido, intente de nuevo", cause);
    }
}