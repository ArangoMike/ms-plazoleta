package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;

import java.util.Optional;

public interface IRestaurantPersistencePort {
    Restaurant saveRestaurant(Restaurant restaurant);
    boolean existsByNit(String nit);
    Optional<Restaurant> findById(Long restaurantId);
    boolean existsById(Long restaurantId);
    PageResult<Restaurant> findAllOrderedByName(Pagination pagination);
}
