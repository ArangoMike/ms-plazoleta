package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyDishUpdateException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishDescriptionException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;

public class UpdateDishUseCase implements IUpdateDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final RestaurantOwnershipValidator restaurantOwnershipValidator;

    public UpdateDishUseCase(IDishPersistencePort dishPersistencePort,
                             RestaurantOwnershipValidator restaurantOwnershipValidator) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantOwnershipValidator = restaurantOwnershipValidator;
    }

    @Override
    public Dish updateDish(Long dishId, DishUpdate update) {
        validateHasChanges(update);

        Dish dish = dishPersistencePort.findById(dishId)
                .orElseThrow(DishNotFoundException::new);
        restaurantOwnershipValidator.validateRequesterOwns(dish.getRestaurantId());

        dish.applyUpdate(update);
        validateDish(dish);

        return dishPersistencePort.saveDish(dish);
    }

    private void validateHasChanges(DishUpdate update) {
        if (update == null || !update.hasChanges()) {
            throw new EmptyDishUpdateException();
        }
    }

    private void validateDish(Dish dish) {
        if (!dish.hasValidPrice()) {
            throw new InvalidDishPriceException();
        }
        if (!dish.hasValidDescription()) {
            throw new InvalidDishDescriptionException();
        }
    }
}