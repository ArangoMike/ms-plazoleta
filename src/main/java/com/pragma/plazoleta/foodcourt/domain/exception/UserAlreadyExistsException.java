package com.pragma.plazoleta.foodcourt.domain.exception;

public class UserAlreadyExistsException extends DomainException {

    private static final String DEFAULT_MESSAGE = "Ya existe un usuario registrado con ese correo o documento";

    public UserAlreadyExistsException(String message) {
        super(message == null || message.isBlank() ? DEFAULT_MESSAGE : message);
    }
}