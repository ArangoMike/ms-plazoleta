package com.pragma.plazoleta.foodcourt.domain.exception;

public class UserIsNotOwnerException extends DomainException {
    public UserIsNotOwnerException() {
        super("El usuario indicado no tiene rol de propietario");
    }
}
