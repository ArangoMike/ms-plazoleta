package com.pragma.plazoleta.foodcourt.domain.exception;

public class EmptyOrderException extends DomainException {
    public EmptyOrderException() {
        super("El pedido debe tener al menos un plato");
    }
}
