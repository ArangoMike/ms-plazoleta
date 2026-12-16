package com.pragma.plazoleta.foodcourt.domain.spi;

import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;

import java.util.Optional;

public interface IDishPersistencePort {

    Dish saveDish(Dish dish);
    boolean existsByRestaurantIdAndName(Long restaurantId, String name);
    Optional<Dish> findById(Long dishId);
    PageResult<MenuDish> findActiveByRestaurant(Long restaurantId, Long categoryId, Pagination pagination);
}