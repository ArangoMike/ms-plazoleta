package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantDishesServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;

public class ListRestaurantDishesUseCase implements IListRestaurantDishesServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;

    public ListRestaurantDishesUseCase(IDishPersistencePort dishPersistencePort,
                                       IRestaurantPersistencePort restaurantPersistencePort,
                                       ICategoryPersistencePort categoryPersistencePort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
    }

    @Override
    public PageResult<MenuDish> listRestaurantDishes(Long restaurantId, Long categoryId, Pagination pagination) {
        if (!restaurantPersistencePort.existsById(restaurantId)) {
            throw new RestaurantNotFoundException();
        }
        if (categoryId != null && !categoryPersistencePort.existsById(categoryId)) {
            throw new CategoryNotFoundException();
        }
        return dishPersistencePort.findActiveByRestaurant(restaurantId, categoryId, pagination);
    }
}
