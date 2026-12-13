package com.pragma.plazoleta.foodcourt.domain.spi;

public interface ICategoryPersistencePort {

    boolean existsById(Long categoryId);
}