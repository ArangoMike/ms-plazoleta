package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderCannotBeCancelledException extends DomainException {
    public OrderCannotBeCancelledException() {
        super("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse");
    }
}