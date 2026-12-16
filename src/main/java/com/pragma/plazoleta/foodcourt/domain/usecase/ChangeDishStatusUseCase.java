package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IChangeDishStatusServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;

public class ChangeDishStatusUseCase implements IChangeDishStatusServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final RestaurantOwnershipValidator restaurantOwnershipValidator;

    public ChangeDishStatusUseCase(IDishPersistencePort dishPersistencePort,
                                   RestaurantOwnershipValidator restaurantOwnershipValidator) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantOwnershipValidator = restaurantOwnershipValidator;
    }

    @Override
    public Dish changeDishStatus(Long dishId, boolean active) {
        Dish dish = dishPersistencePort.findById(dishId)
                .orElseThrow(DishNotFoundException::new);
        restaurantOwnershipValidator.validateRequesterOwns(dish.getRestaurantId());

        if (dish.hasStatus(active)) {
            return dish;
        }
        dish.changeStatus(active);
        return dishPersistencePort.saveDish(dish);
    }
}
