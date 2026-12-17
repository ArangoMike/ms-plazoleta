package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidOrderDishesException extends DomainException {
    public InvalidOrderDishesException() {
        super("Todos los platos deben existir, estar habilitados y pertenecer al restaurante del pedido");
    }
}
