package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidDishPriceException extends DomainException {
  public InvalidDishPriceException() {
    super("El precio del plato debe ser un número entero mayor a 0");
  }
}