package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantsServicePort;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;

public class ListRestaurantsUseCase implements IListRestaurantsServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;

    public ListRestaurantsUseCase(IRestaurantPersistencePort restaurantPersistencePort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
    }

    @Override
    public PageResult<Restaurant> listRestaurants(Pagination pagination) {
        return restaurantPersistencePort.findAllOrderedByName(pagination);
    }
}
