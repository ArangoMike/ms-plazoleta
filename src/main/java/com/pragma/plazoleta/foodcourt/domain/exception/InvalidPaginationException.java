package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidPaginationException extends DomainException {
    public InvalidPaginationException(int maxSize) {
        super("La página debe ser mayor o igual a 0 y el tamaño debe estar entre 1 y " + maxSize);
    }
}
