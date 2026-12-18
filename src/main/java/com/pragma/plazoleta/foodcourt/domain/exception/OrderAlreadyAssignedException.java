package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderAlreadyAssignedException extends DomainException {
    public OrderAlreadyAssignedException() {
        super("El pedido ya fue asignado a otro empleado");
    }
}
