package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChangeDishStatusUseCaseTest {

    private static final Long DISH_ID = 5L;
    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;
    private static final Long OTHER_OWNER_ID = 2L;

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private ChangeDishStatusUseCase changeDishStatusUseCase;

    @BeforeEach
    void setUp() {
        RestaurantOwnershipValidator ownershipValidator =
                new RestaurantOwnershipValidator(restaurantPersistencePort, authenticatedUserPort);
        changeDishStatusUseCase = new ChangeDishStatusUseCase(dishPersistencePort, ownershipValidator);
    }

    @Test
    void changeDishStatus_whenOwnerDisablesActiveDish_savesItAsInactive() {
        givenExistingDish(true);
        givenRequester(OWNER_ID);
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = changeDishStatusUseCase.changeDishStatus(DISH_ID, false);

        Dish saved = captureSavedDish();
        assertFalse(saved.getActive());
        assertEquals("Bandeja paisa", saved.getName());
        assertEquals(25000, saved.getPrice());
        assertFalse(result.getActive());
    }

    @Test
    void changeDishStatus_whenOwnerEnablesInactiveDish_savesItAsActive() {
        givenExistingDish(false);
        givenRequester(OWNER_ID);
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = changeDishStatusUseCase.changeDishStatus(DISH_ID, true);

        assertTrue(captureSavedDish().getActive());
        assertTrue(result.getActive());
    }

    @Test
    void changeDishStatus_whenDishAlreadyHasRequestedStatus_returnsItWithoutSaving() {
        Dish dish = givenExistingDish(false);
        givenRequester(OWNER_ID);

        Dish result = changeDishStatusUseCase.changeDishStatus(DISH_ID, false);

        assertSame(dish, result);
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void changeDishStatus_whenDishDoesNotExist_throwsAndDoesNotCheckOwnership() {
        when(dishPersistencePort.findById(DISH_ID)).thenReturn(Optional.empty());

        assertThrows(DishNotFoundException.class, () -> changeDishStatusUseCase.changeDishStatus(DISH_ID, false));
        verifyNoInteractions(restaurantPersistencePort, authenticatedUserPort);
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void changeDishStatus_whenRequesterIsNotTheOwner_throwsAndDoesNotSave() {
        givenExistingDish(true);
        givenRequester(OTHER_OWNER_ID);

        assertThrows(UserIsNotRestaurantOwnerException.class,
                () -> changeDishStatusUseCase.changeDishStatus(DISH_ID, false));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    private Dish givenExistingDish(boolean active) {
        Dish dish = new Dish(DISH_ID, "Bandeja paisa", 25000, "Plato típico antioqueño",
                "https://img.com/bandeja.png", 2L, RESTAURANT_ID, active);
        when(dishPersistencePort.findById(DISH_ID)).thenReturn(Optional.of(dish));
        return dish;
    }

    private void givenRequester(Long userId) {
        Restaurant restaurant = new Restaurant(RESTAURANT_ID, "La Fonda", "900123456",
                "Calle 1 # 2-3", "+573001234567", "https://logo.com/l.png", OWNER_ID);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(userId);
    }

    private Dish captureSavedDish() {
        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishPersistencePort).saveDish(captor.capture());
        return captor.getValue();
    }
}
