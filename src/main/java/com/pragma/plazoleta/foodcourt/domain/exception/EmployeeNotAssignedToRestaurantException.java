package com.pragma.plazoleta.foodcourt.domain.exception;

public class EmployeeNotAssignedToRestaurantException extends DomainException {
    public EmployeeNotAssignedToRestaurantException() {
        super("El empleado no está asociado a ningún restaurante");
    }
}
