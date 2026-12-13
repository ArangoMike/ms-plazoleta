package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;

public interface IDishPersistencePort {

    Dish saveDish(Dish dish);
    boolean existsByRestaurantIdAndName(Long restaurantId, String name);
}