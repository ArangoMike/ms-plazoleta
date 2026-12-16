package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;

public class CreateDishUseCase implements ICreateDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;
    private final RestaurantOwnershipValidator restaurantOwnershipValidator;

    public CreateDishUseCase(IDishPersistencePort dishPersistencePort,
                             ICategoryPersistencePort categoryPersistencePort,
                             RestaurantOwnershipValidator restaurantOwnershipValidator) {
        this.dishPersistencePort = dishPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
        this.restaurantOwnershipValidator = restaurantOwnershipValidator;
    }

    @Override
    public Dish createDish(Dish dish) {
        validatePrice(dish);
        restaurantOwnershipValidator.validateRequesterOwns(dish.getRestaurantId());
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