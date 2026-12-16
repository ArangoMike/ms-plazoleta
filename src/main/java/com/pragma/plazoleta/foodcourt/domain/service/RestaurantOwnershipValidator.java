package com.pragma.plazoleta.foodcourt.domain.service;

import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;

public class RestaurantOwnershipValidator {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IAuthenticatedUserPort authenticatedUserPort;

    public RestaurantOwnershipValidator(IRestaurantPersistencePort restaurantPersistencePort,
                                        IAuthenticatedUserPort authenticatedUserPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.authenticatedUserPort = authenticatedUserPort;
    }

    public void validateRequesterOwns(Long restaurantId) {
        Restaurant restaurant = restaurantPersistencePort.findById(restaurantId)
                .orElseThrow(RestaurantNotFoundException::new);
        if (!restaurant.isOwnedBy(authenticatedUserPort.getCurrentUserId())) {
            throw new UserIsNotRestaurantOwnerException();
        }
    }
}
