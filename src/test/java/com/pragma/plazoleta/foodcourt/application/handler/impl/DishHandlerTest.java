package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.response.CategorySummaryResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.MenuDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IDishResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.IChangeDishStatusServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantDishesServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IUpdateDishServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.plazoleta.foodcourt.domain.model.Category;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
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
class DishHandlerTest {

    @Mock
    private ICreateDishServicePort createDishServicePort;
    @Mock
    private IUpdateDishServicePort updateDishServicePort;
    @Mock
    private IChangeDishStatusServicePort changeDishStatusServicePort;
    @Mock
    private IListRestaurantDishesServicePort listRestaurantDishesServicePort;
    @Mock
    private IDishRequestMapper dishRequestMapper;
    @Mock
    private IDishResponseMapper dishResponseMapper;
    @InjectMocks
    private DishHandler dishHandler;

    @Test
    void listRestaurantDishes_mapsDomainPageToResponse() {
        MenuDish dish = new MenuDish(1L, "Bandeja paisa", "Plato típico", 35000,
                "https://example.com/bandeja.png", new Category(3L, "Típicos"));
        MenuDishResponseDto dto = new MenuDishResponseDto(1L, "Bandeja paisa", "Plato típico", 35000,
                "https://example.com/bandeja.png", new CategorySummaryResponseDto(3L, "Típicos"));
        when(listRestaurantDishesServicePort.listRestaurantDishes(10L, 3L, new Pagination(0, 10)))
                .thenReturn(new PageResult<>(List.of(dish), 0, 10, 1, 1));
        when(dishResponseMapper.toMenuResponse(dish)).thenReturn(dto);

        PageResponseDto<MenuDishResponseDto> response = dishHandler.listRestaurantDishes(10L, 3L, 0, 10);

        assertEquals(new PageResponseDto<>(List.of(dto), 0, 10, 1, 1), response);
    }

    @Test
    void listRestaurantDishes_withInvalidPagination_throwsWithoutCallingUseCase() {
        assertThrows(InvalidPaginationException.class, () -> dishHandler.listRestaurantDishes(10L, null, 0, 51));
        verifyNoInteractions(listRestaurantDishesServicePort);
    }
}
