package com.pragma.plazoleta.foodcourt.domain.exception;

public class CustomerNotFoundException extends DomainException {
    public CustomerNotFoundException() {
        super("No se encontró el cliente del pedido para notificarlo");
    }
}
