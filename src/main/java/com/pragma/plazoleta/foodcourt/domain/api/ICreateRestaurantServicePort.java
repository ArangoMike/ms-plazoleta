package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;


public interface ICreateRestaurantServicePort {

    Restaurant createRestaurant(Restaurant restaurant);
}