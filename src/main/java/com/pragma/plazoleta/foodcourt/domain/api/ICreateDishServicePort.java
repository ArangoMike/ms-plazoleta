package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;

public interface ICreateDishServicePort {

    Dish createDish(Dish dish);
}