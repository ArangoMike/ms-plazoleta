package com.pragma.plazoleta.foodcourt.domain.exception;

public class CategoryNotFoundException extends DomainException {
  public CategoryNotFoundException() {
    super("No existe una categoría con el id indicado");
  }
}