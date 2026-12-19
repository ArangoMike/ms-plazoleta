package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotReadyException extends DomainException {
    public OrderNotReadyException() {
        super("Solo se pueden entregar los pedidos en estado listo");
    }
}
