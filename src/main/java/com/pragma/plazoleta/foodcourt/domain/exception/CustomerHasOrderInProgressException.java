package com.pragma.plazoleta.foodcourt.domain.exception;

public class CustomerHasOrderInProgressException extends DomainException {
    public CustomerHasOrderInProgressException() {
        super("Ya tienes un pedido en proceso");
    }
}
