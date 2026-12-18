package com.pragma.plazoleta.foodcourt.domain.exception;

public class OrderNotFromEmployeeRestaurantException extends DomainException {
    public OrderNotFromEmployeeRestaurantException() {
        super("El pedido no pertenece al restaurante del empleado");
    }
}
