package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;

public interface IUpdateDishServicePort {

    Dish updateDish(Long dishId, DishUpdate update);
}