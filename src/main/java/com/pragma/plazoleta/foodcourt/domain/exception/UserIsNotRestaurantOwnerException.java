package com.pragma.plazoleta.foodcourt.domain.exception;

public class UserIsNotRestaurantOwnerException extends DomainException {
    public UserIsNotRestaurantOwnerException() {
        super("Solo el propietario del restaurante puede realizar esta operación");
    }
}