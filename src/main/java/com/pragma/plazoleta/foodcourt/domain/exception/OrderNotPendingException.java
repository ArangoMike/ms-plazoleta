package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotPendingException extends DomainException {
    public OrderNotPendingException() {
        super("Solo se pueden asignar pedidos en estado pendiente");
    }
}
