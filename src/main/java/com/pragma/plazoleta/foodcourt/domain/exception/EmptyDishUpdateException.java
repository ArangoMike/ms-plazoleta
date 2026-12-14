package com.pragma.plazoleta.foodcourt.domain.exception;

public class EmptyDishUpdateException extends DomainException {
    public EmptyDishUpdateException() {
        super("Debe enviar al menos el precio o la descripción a modificar");
    }
}