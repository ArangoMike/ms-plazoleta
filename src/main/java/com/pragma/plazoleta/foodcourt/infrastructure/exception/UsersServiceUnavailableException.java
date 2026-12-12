package com.pragma.plazoleta.foodcourt.infrastructure.exception;

public class UsersServiceUnavailableException extends RuntimeException {
    public UsersServiceUnavailableException(Throwable cause) {
        super("El servicio de usuarios no está disponible, intente más tarde", cause);
    }
}