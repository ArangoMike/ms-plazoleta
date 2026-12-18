package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotInPreparationException extends DomainException {
    public OrderNotInPreparationException() {
        super("Solo se pueden marcar como listos los pedidos en estado en preparación");
    }
}
