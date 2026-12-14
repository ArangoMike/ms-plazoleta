package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;

import java.util.Optional;

public interface IDishPersistencePort {

    Dish saveDish(Dish dish);
    boolean existsByRestaurantIdAndName(Long restaurantId, String name);
    Optional<Dish> findById(Long dishId);
}