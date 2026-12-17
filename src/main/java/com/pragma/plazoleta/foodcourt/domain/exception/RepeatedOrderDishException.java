package com.pragma.plazoleta.foodcourt.domain.exception;

public class RepeatedOrderDishException extends DomainException {
    public RepeatedOrderDishException() {
        super("El pedido no puede repetir platos; indica la cantidad en un solo registro");
    }
}
