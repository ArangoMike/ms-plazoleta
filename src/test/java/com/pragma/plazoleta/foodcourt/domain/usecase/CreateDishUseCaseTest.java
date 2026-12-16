package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.DishNameAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidDishPriceException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.UserIsNotRestaurantOwnerException;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.service.RestaurantOwnershipValidator;
import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateDishUseCaseTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 1L;
    private static final Long CATEGORY_ID = 2L;

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private ICategoryPersistencePort categoryPersistencePort;
    @Mock
    private IAuthenticatedUserPort authenticatedUserPort;

    private CreateDishUseCase createDishUseCase;

    @BeforeEach
    void setUp() {
        RestaurantOwnershipValidator ownershipValidator =
                new RestaurantOwnershipValidator(restaurantPersistencePort, authenticatedUserPort);
        createDishUseCase = new CreateDishUseCase(dishPersistencePort, categoryPersistencePort, ownershipValidator);
    }

    @Test
    void createDish_whenRequesterIsOwner_sendsCleanDishToPersistenceAndReturnsSavedOne() {
        Dish dish = validDish();
        dish.setName("  Bandeja paisa  ");
        dish.setActive(false);
        dish.setId(99L);
        givenRestaurantOwnedBy();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(categoryPersistencePort.existsById(CATEGORY_ID)).thenReturn(true);
        when(dishPersistencePort.existsByRestaurantIdAndName(RESTAURANT_ID, "Bandeja paisa")).thenReturn(false);
        when(dishPersistencePort.saveDish(any(Dish.class))).thenAnswer(invocation -> {
            Dish toSave = invocation.getArgument(0);
            return new Dish(1L, toSave.getName(), toSave.getPrice(), toSave.getDescription(),
                    toSave.getImageUrl(), toSave.getCategoryId(), toSave.getRestaurantId(), toSave.getActive());
        });

        Dish result = createDishUseCase.createDish(dish);

        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishPersistencePort).saveDish(captor.capture());
        Dish sentToPersistence = captor.getValue();
        assertNull(sentToPersistence.getId());
        assertTrue(sentToPersistence.getActive());
        assertEquals("Bandeja paisa", sentToPersistence.getName());
        assertEquals(RESTAURANT_ID, sentToPersistence.getRestaurantId());

        assertEquals(1L, result.getId());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void createDish_whenPriceIsNotPositive_throwsAndDoesNotTouchPorts(Integer price) {
        Dish dish = validDish();
        dish.setPrice(price);

        assertThrows(InvalidDishPriceException.class, () -> createDishUseCase.createDish(dish));
        verifyNoInteractions(restaurantPersistencePort, categoryPersistencePort,
                authenticatedUserPort, dishPersistencePort);
    }

    @Test
    void createDish_whenRestaurantDoesNotExist_throwsAndDoesNotSave() {
        Dish dish = validDish();
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());

        assertThrows(RestaurantNotFoundException.class, () -> createDishUseCase.createDish(dish));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void createDish_whenRequesterIsNotTheOwner_throwsAndDoesNotSave() {
        Dish dish = validDish();
        givenRestaurantOwnedBy();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(2L);

        assertThrows(UserIsNotRestaurantOwnerException.class, () -> createDishUseCase.createDish(dish));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void createDish_whenCategoryDoesNotExist_throwsAndDoesNotSave() {
        Dish dish = validDish();
        givenRestaurantOwnedBy();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(categoryPersistencePort.existsById(CATEGORY_ID)).thenReturn(false);

        assertThrows(CategoryNotFoundException.class, () -> createDishUseCase.createDish(dish));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    @Test
    void createDish_whenNameAlreadyExistsInRestaurant_throwsAndDoesNotSave() {
        Dish dish = validDish();
        givenRestaurantOwnedBy();
        when(authenticatedUserPort.getCurrentUserId()).thenReturn(OWNER_ID);
        when(categoryPersistencePort.existsById(CATEGORY_ID)).thenReturn(true);
        when(dishPersistencePort.existsByRestaurantIdAndName(RESTAURANT_ID, "Bandeja paisa")).thenReturn(true);

        assertThrows(DishNameAlreadyExistsException.class, () -> createDishUseCase.createDish(dish));
        verify(dishPersistencePort, never()).saveDish(any());
    }

    private void givenRestaurantOwnedBy() {
        Restaurant restaurant = new Restaurant(RESTAURANT_ID, "La Fonda", "900123456",
                "Calle 1 # 2-3", "+573001234567", "https://logo.com/l.png", CreateDishUseCaseTest.OWNER_ID);
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(restaurant));
    }

    private Dish validDish() {
        return new Dish(null, "Bandeja paisa", 25000, "Plato típico antioqueño",
                "https://img.com/bandeja.png", CATEGORY_ID, RESTAURANT_ID, null);
    }
}