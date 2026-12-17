package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidOrderQuantityException extends DomainException {
    public InvalidOrderQuantityException() {
        super("La cantidad de cada plato debe ser mayor a 0");
    }
}
