package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;

import java.util.Optional;

public interface IRestaurantPersistencePort {
    Restaurant saveRestaurant(Restaurant restaurant);
    boolean existsByNit(String nit);
    Optional<Restaurant> findById(Long restaurantId);
}