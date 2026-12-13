package com.pragma.plazoleta.foodcourt.domain.exception;

public class DishNameAlreadyExistsException extends DomainException {
  public DishNameAlreadyExistsException() {
    super("El restaurante ya tiene un plato con ese nombre");
  }
}