package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.DishNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmptyDishUpdateException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishDescriptionException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.DishUpdate;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateDishUseCaseTest {

    private static final Long DISH_ID = 5L;
    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;
    private static final Integer ORIGINAL_PRICE = 25000;
    private static final String ORIGINAL_DESCRIPTION = "Plato típico antioqueño";

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private UpdateDishUseCase updateDishUseCase;

    @BeforeEach
    void setUp() {
        RestaurantOwnershipValidator ownershipValidator =
                new RestaurantOwnershipValidator(restaurantPersistencePort, authenticatedUserPort);
        updateDishUseCase = new UpdateDishUseCase(dishPersistencePort, ownershipValidator);
    }

    @Test
    void updateDish_whenOwnerSendsPriceAndDescription_updatesOnlyThoseFields() {
        givenExistingDish();
        givenRequesterIsOwner();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Dish result = updateDishUseCase.updateDish(DISH_ID, new DishUpdate(30000, "  Nueva descripción  "));

        Dish saved = captureSavedDish();
        assertEquals(30000, saved.getPrice());
        assertEquals("Nueva descripción", saved.getDescription());
        assertEquals("Bandeja paisa", saved.getName());
        assertEquals(2L, saved.getCategoryId());
        assertEquals(RESTAURANT_ID, saved.getRestaurantId());
        assertTrue(saved.getActive());
        assertEquals(30000, result.getPrice());
    }

    @Test
    void updateDish_whenOnlyPriceIsSent_keepsOriginalDescription() {
        givenExistingDish();
        givenRequesterIsOwner();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(18000, null));

        Dish saved = captureSavedDish();
        assertEquals(18000, saved.getPrice());
        assertEquals(ORIGINAL_DESCRIPTION, saved.getDescription());
    }

    @Test
    void updateDish_whenOnlyDescriptionIsSent_keepsOriginalPrice() {
        givenExistingDish();
        givenRequesterIsOwner();
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

        updateDishUseCase.updateDish(DISH_ID, new DishUpdate(null, "Con chicharrón extra"));

        Dish saved = captureSavedDish();
        assertEquals(ORIGINAL_PRICE, saved.getPrice());
        assertEquals("Con chicharrón extra", saved.getDescription());
    }

    @Test
    void updateDish_whenNoChangesAreSent_throwsAndDoesNotTouchPorts() {
        DishUpdate emptyUpdate = new DishUpdate(null, null);

        assertThrows(EmptyDishUpdateException.class, () -> updateDishUseCase.updateDish(DISH_ID, emptyUpdate));
        verifyNoInteractions(dishPersistencePort, restaurantPersistencePort, authenticatedUserPort);
    }

    @Test
    void updateDish_whenDishDoesNotExist_throwsAndDoesNotSave() {
        when(dishPersistencePort.findById(DISH_ID)).thenReturn(Optional.empty());
        DishUpdate update = new DishUpdate(30000, null);

        assertThrows(DishNotFoundException.class, () -> updateDishUseCase.updateDish(DISH_ID, update));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void updateDish_whenRequesterIsNotTheOwner_throwsAndDoesNotSave() {
        givenExistingDish();
        givenRestaurant();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(2L);
        DishUpdate update = new DishUpdate(30000, null);

        assertThrows(UserIsNotRestaurantOwnerException.class, () -> updateDishUseCase.updateDish(DISH_ID, update));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void updateDish_whenPriceIsNotPositive_throwsAndDoesNotSave(Integer price) {
        givenExistingDish();
        givenRequesterIsOwner();
        DishUpdate update = new DishUpdate(price, null);

        assertThrows(InvalidDishPriceException.class, () -> updateDishUseCase.updateDish(DISH_ID, update));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void updateDish_whenDescriptionIsBlank_throwsAndDoesNotSave() {
        givenExistingDish();
        givenRequesterIsOwner();
        DishUpdate update = new DishUpdate(null, "   ");

        assertThrows(InvalidDishDescriptionException.class, () -> updateDishUseCase.updateDish(DISH_ID, update));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    private void givenExistingDish() {
        Dish dish = new Dish(DISH_ID, "Bandeja paisa", ORIGINAL_PRICE, ORIGINAL_DESCRIPTION,
                "https://img.com/bandeja.png", 2L, RESTAURANT_ID, true);
        when(dishPersistencePort.findById(DISH_ID)).thenReturn(Optional.of(dish));
    }

    private void givenRestaurant() {
        Restaurant restaurant = new Restaurant(RESTAURANT_ID, "La Fonda", "900123456",
                "Calle 1 # 2-3", "+573001234567", "https://logo.com/l.png", OWNER_ID);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private void givenRequesterIsOwner() {
        givenRestaurant();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
    }

    private Dish captureSavedDish() {
        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishPersistencePort).saveDish(captor.capture());
        return captor.getValue();
    }
}