package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.api.ICreateRestaurantServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.NitAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.model.Role;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;

public class CreateRestaurantUseCase implements ICreateRestaurantServicePort {

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort userClientPort;

    public CreateRestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort,
                                   IUserClientPort userClientPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.userClientPort = userClientPort;
    }

    @Override
    public Restaurant createRestaurant(Restaurant restaurant) {
        validateNitIsAvailable(restaurant.getNit());
        validateUserIsOwner(restaurant.getOwnerId());
        return restaurantPersistencePort.saveRestaurant(restaurant);
    }

    private void validateNitIsAvailable(String nit) {
        if (restaurantPersistencePort.existsByNit(nit)) {
            throw new NitAlreadyExistsException();
        }
    }

    private void validateUserIsOwner(Long ownerId) {
        Role role = userClientPort.findRoleByUserId(ownerId)
                .orElseThrow(OwnerNotFoundException::new);
        if (role != Role.OWNER) {
            throw new UserIsNotOwnerException();
        }
    }
}