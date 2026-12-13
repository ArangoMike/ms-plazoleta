package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;

public class CreateDishUseCase implements ICreateDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public CreateDishUseCase(IDishPersistencePort dishPersistencePort,
                             IRestaurantPersistencePort restaurantPersistencePort,
                             ICategoryPersistencePort categoryPersistencePort,
                             IAuthenticatedUserPort authenticatedUserPort) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    @Override
    public Dish createDish(Dish dish) {
        validatePrice(dish);
        validateRequesterOwnsRestaurant(dish.getRestaurantId());
        validateCategoryExists(dish.getCategoryId());

        dish.setName(dish.getName().trim());
        validateNameIsAvailable(dish.getRestaurantId(), dish.getName());

        dish.setId(null);
        dish.setActive(true);
        return dishPersistencePort.saveDish(dish);
    }

    private void validatePrice(Dish dish) {
        if (!dish.hasValidPrice()) {
            throw new InvalidDishPriceException();
        }
    }

    private void validateRequesterOwnsRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(RestaurantNotFoundException::new);
        if (!restaurant.isOwnedBy(authenticatedUserPort.getCurrentUserId())) {
            throw new UserIsNotRestaurantOwnerException();
        }
    }

    private void validateCategoryExists(Long categoryId) {
        if (!categoryPersistencePort.existsById(categoryId)) {
            throw new CategoryNotFoundException();
        }
    }

    private void validateNameIsAvailable(Long restaurantId, String name) {
        if (dishPersistencePort.existsByRestaurantIdAndName(restaurantId, name)) {
            throw new DishNameAlreadyExistsException();
        }
    }
}