package com.pragma.plazoleta.foodcourt.domain.service;

import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantOwnershipValidatorTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;
    private static final Long OTHER_USER_ID = 2L;

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;
    @InjectMocks
    private RestaurantOwnershipValidator restaurantOwnershipValidator;

    @Test
    void validateRequesterOwns_whenRequesterIsTheOwner_doesNotThrow() {
        givenRestaurant();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);

        assertDoesNotThrow(() -> restaurantOwnershipValidator.validateRequesterOwns(RESTAURANT_ID));
    }

    @Test
    void validateRequesterOwns_whenRequesterIsNotTheOwner_throws() {
        givenRestaurant();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OTHER_USER_ID);

        assertThrows(UserIsNotRestaurantOwnerException.class,
                () -> restaurantOwnershipValidator.validateRequesterOwns(RESTAURANT_ID));
    }

    @Test
    void validateRequesterOwns_whenRestaurantDoesNotExist_throwsWithoutAskingForTheUser() {
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class,
                () -> restaurantOwnershipValidator.validateRequesterOwns(RESTAURANT_ID));
        verifyNoInteractions(authenticatedUserPort);
    }

    private void givenRestaurant() {
        Restaurant restaurant = new Restaurant(RESTAURANT_ID, "La Fonda", "900123456",
                "Calle 1 # 2-3", "+573001234567", "https://logo.com/l.png", OWNER_ID);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }
}
