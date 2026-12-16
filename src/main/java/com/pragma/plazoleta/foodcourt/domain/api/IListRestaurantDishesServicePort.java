package com.pragma.plazoleta.foodcourt.domain.api;

import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;

public interface IListRestaurantDishesServicePort {

    PageResult<MenuDish> listRestaurantDishes(Long restaurantId, Long categoryId, Pagination pagination);
}
