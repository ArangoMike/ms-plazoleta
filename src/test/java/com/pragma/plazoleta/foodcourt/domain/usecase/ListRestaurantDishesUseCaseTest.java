package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.exception.CategoryNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Category;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.ICategoryPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IDishPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListRestaurantDishesUseCaseTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long CATEGORY_ID = 3L;

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private ICategoryPersistencePort categoryPersistencePort;
    @InjectMocks
    private ListRestaurantDishesUseCase listRestaurantDishesUseCase;

    @Test
    void listRestaurantDishes_whenRestaurantDoesNotExist_throwsRestaurantNotFound() {
        Pagination pagination = new Pagination(0, 10);
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(false);

        assertThrows(RestaurantNotFoundException.class,
                () -> listRestaurantDishesUseCase.listRestaurantDishes(RESTAURANT_ID, CATEGORY_ID, pagination));

        verifyNoInteractions(categoryPersistencePort, dishPersistencePort);
    }

    @Test
    void listRestaurantDishes_whenCategoryDoesNotExist_throwsCategoryNotFound() {
        Pagination pagination = new Pagination(0, 10);
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(true);
        when(categoryPersistencePort.existsById(CATEGORY_ID)).thenReturn(false);

        assertThrows(CategoryNotFoundException.class,
                () -> listRestaurantDishesUseCase.listRestaurantDishes(RESTAURANT_ID, CATEGORY_ID, pagination));

        verifyNoInteractions(dishPersistencePort);
    }

    @Test
    void listRestaurantDishes_withoutCategory_returnsPageWithoutCheckingCategories() {
        Pagination pagination = new Pagination(0, 10);
        PageResult<MenuDish> expected = new PageResult<>(List.of(menuDish(1L, "Bandeja paisa")), 0, 10, 1, 1);
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(true);
        when(dishPersistencePort.findActiveByRestaurant(RESTAURANT_ID, null, pagination)).thenReturn(expected);

        PageResult<MenuDish> result = listRestaurantDishesUseCase.listRestaurantDishes(RESTAURANT_ID, null, pagination);

        assertEquals(expected, result);
        verifyNoInteractions(categoryPersistencePort);
    }

    @Test
    void listRestaurantDishes_withExistingCategory_returnsFilteredPage() {
        Pagination pagination = new Pagination(1, 5);
        PageResult<MenuDish> expected = new PageResult<>(List.of(menuDish(2L, "Sancocho")), 1, 5, 6, 2);
        when(restaurantPersistencePort.existsById(RESTAURANT_ID)).thenReturn(true);
        when(categoryPersistencePort.existsById(CATEGORY_ID)).thenReturn(true);
        when(dishPersistencePort.findActiveByRestaurant(RESTAURANT_ID, CATEGORY_ID, pagination)).thenReturn(expected);

        PageResult<MenuDish> result = listRestaurantDishesUseCase.listRestaurantDishes(
                RESTAURANT_ID, CATEGORY_ID, pagination);

        assertEquals(expected, result);
    }

    private MenuDish menuDish(Long id, String name) {
        return new MenuDish(id, name, "Plato típico", 35000, "https://example.com/" + id + ".png",
                new Category(CATEGORY_ID, "Típicos"));
    }
}
