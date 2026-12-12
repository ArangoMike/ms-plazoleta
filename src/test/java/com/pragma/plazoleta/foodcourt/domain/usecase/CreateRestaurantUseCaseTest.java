package com.pragma.plazoleta.foodcourt.domain.usecase;


import com.pragma.plazoleta.foodcourt.domain.exception.NitAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.OwnerNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.model.Role;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CreateRestaurantUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IUserClientPort userClientPort;
    @InjectMocks
    private CreateRestaurantUseCase createRestaurantUseCase;

    @Test
    void createRestaurant_whenUserIsOwner_savesRestaurant() {
        Restaurant restaurant = validRestaurant();
        when(restaurantPersistencePort.existsByNit(restaurant.getNit())).thenReturn(false);
        when(userClientPort.findRoleByUserId(1L)).thenReturn(Optional.of(Role.OWNER));
        when(restaurantPersistencePort.saveRestaurant(restaurant)).thenReturn(restaurant);

        Restaurant result = createRestaurantUseCase.createRestaurant(restaurant);

        assertEquals(restaurant, result);
        verify(restaurantPersistencePort).saveRestaurant(restaurant);
    }

    @Test
    void createRestaurant_whenOwnerDoesNotExist_throwsAndDoesNotSave() {
        Restaurant restaurant = validRestaurant();
        when(restaurantPersistencePort.existsByNit(any())).thenReturn(false);
        when(userClientPort.findRoleByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(OwnerNotFoundException.class,
                () -> createRestaurantUseCase.createRestaurant(restaurant));
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    @Test
    void createRestaurant_whenUserIsNotOwner_throwsAndDoesNotSave() {
        Restaurant restaurant = validRestaurant();
        when(restaurantPersistencePort.existsByNit(any())).thenReturn(false);
        when(userClientPort.findRoleByUserId(1L)).thenReturn(Optional.of(Role.CUSTOMER));

        assertThrows(UserIsNotOwnerException.class,
                () -> createRestaurantUseCase.createRestaurant(restaurant));
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    @Test
    void createRestaurant_whenNitAlreadyExists_throwsWithoutCallingUsersService() {
        Restaurant restaurant = validRestaurant();
        when(restaurantPersistencePort.existsByNit(restaurant.getNit())).thenReturn(true);

        assertThrows(NitAlreadyExistsException.class,
                () -> createRestaurantUseCase.createRestaurant(restaurant));
        verifyNoInteractions(userClientPort);
        verify(restaurantPersistencePort, never()).saveRestaurant(any());
    }

    private Restaurant validRestaurant() {
        return new Restaurant(null, "La Parrilla 2", "900123456", "Calle 10 # 20-30",
                "+573005698325", "https://cdn.plazoleta.com/logo.png", 1L);
    }
}