package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidDishDescriptionException extends DomainException {
    public InvalidDishDescriptionException() {
        super("La descripción del plato no puede estar vacía");
    }
}