package com.pragma.plazoleta.foodcourt.domain.usecase;

import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListRestaurantsUseCaseTest {

    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @InjectMocks
    private ListRestaurantsUseCase listRestaurantsUseCase;

    @Test
    void listRestaurants_returnsPageFromPersistence() {
        Pagination pagination = new Pagination(0, 2);
        PageResult<Restaurant> expected = new PageResult<>(
                List.of(restaurant(1L, "Arepas"), restaurant(2L, "Burgers")), 0, 2, 3, 2);
        when(restaurantPersistencePort.findAllOrderedByName(pagination)).thenReturn(expected);

        PageResult<Restaurant> result = listRestaurantsUseCase.listRestaurants(pagination);

        assertEquals(expected, result);
        verify(restaurantPersistencePort).findAllOrderedByName(pagination);
    }

    @Test
    void listRestaurants_whenThereAreNoRestaurants_returnsEmptyPage() {
        Pagination pagination = new Pagination(0, 10);
        when(restaurantPersistencePort.findAllOrderedByName(pagination))
                .thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));

        PageResult<Restaurant> result = listRestaurantsUseCase.listRestaurants(pagination);

        assertTrue(result.content().isEmpty());
        assertEquals(0, result.totalElements());
    }

    private Restaurant restaurant(Long id, String name) {
        return new Restaurant(id, name, "90012345" + id, "Calle 10 # 20-30",
                "+573005698325", "https://cdn.plazoleta.com/" + id + ".png", 1L);
    }
}
