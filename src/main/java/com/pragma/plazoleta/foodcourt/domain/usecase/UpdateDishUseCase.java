package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyDishUpdateException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishDescriptionException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;

public class UpdateDishUseCase implements IUpdateDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public UpdateDishUseCase(IDishPersistencePort dishPersistencePort,
                             IRestaurantPersistencePort restaurantPersistencePort,
                             IAuthenticatedUserPort authenticatedUserPort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public Dish updateDish(Long dishId, DishUpdate update) {
        validateHasChanges(update);

        Dish dish = dishPersistencePort.findById(dishId)
                .orElseThrow(DishNotFoundException::new);
        validateRequesterOwnsRestaurant(dish.getRestaurantId());

        dish.applyUpdate(update);
        validateDish(dish);

        return dishPersistencePort.saveDish(dish);
    }

    private void validateHasChanges(DishUpdate update) {
        if (update == null || !update.hasChanges()) {
            throw new EmptyDishUpdateException();
        }
    }

    private void validateRequesterOwnsRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(RestaurantNotFoundException::new);
        if (!restaurant.isOwnedBy(authenticatedUserPort.getCurrentUserId())) {
            throw new UserIsNotRestaurantOwnerException();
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