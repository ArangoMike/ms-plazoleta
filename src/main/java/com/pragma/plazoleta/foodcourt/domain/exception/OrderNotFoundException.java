package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotFoundException extends DomainException {
    public OrderNotFoundException() {
        super("El pedido no existe");
    }
}
