package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotAssignedToEmployeeException extends DomainException {
    public OrderNotAssignedToEmployeeException() {
        super("Solo el empleado asignado al pedido puede marcarlo como listo");
    }
}
