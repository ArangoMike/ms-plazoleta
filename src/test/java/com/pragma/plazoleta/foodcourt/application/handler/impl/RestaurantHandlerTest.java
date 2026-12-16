package com.pragma.plazoleta.foodcourt.application.handler.impl;

import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import com.pragma.plazoleta.foodcourt.application.mapper.IRestaurantRequestMapper;
import com.pragma.plazoleta.foodcourt.application.mapper.IRestaurantResponseMapper;
import com.pragma.plazoleta.foodcourt.domain.api.ICreateRestaurantServicePort;
import com.pragma.plazoleta.foodcourt.domain.api.IListRestaurantsServicePort;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidPaginationException;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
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
class RestaurantHandlerTest {

    @Mock
    private ICreateRestaurantServicePort createRestaurantServicePort;
    @Mock
    private IListRestaurantsServicePort listRestaurantsServicePort;
    @Mock
    private IRestaurantRequestMapper restaurantRequestMapper;
    @Mock
    private IRestaurantResponseMapper restaurantResponseMapper;
    @InjectMocks
    private RestaurantHandler restaurantHandler;

    @Test
    void listRestaurants_mapsDomainPageToResponse() {
        Restaurant restaurant = new Restaurant(1L, "Arepas", "900123456", "Calle 10",
                "+573005698325", "https://cdn.plazoleta.com/a.png", 2L);
        RestaurantSummaryResponseDto summary =
                new RestaurantSummaryResponseDto(1L, "Arepas", "https://cdn.plazoleta.com/a.png");
        when(listRestaurantsServicePort.listRestaurants(new Pagination(0, 10)))
                .thenReturn(new PageResult<>(List.of(restaurant), 0, 10, 1, 1));
        when(restaurantResponseMapper.toSummaryResponse(restaurant)).thenReturn(summary);

        PageResponseDto<RestaurantSummaryResponseDto> response = restaurantHandler.listRestaurants(0, 10);

        assertEquals(new PageResponseDto<>(List.of(summary), 0, 10, 1, 1), response);
    }

    @Test
    void listRestaurants_withInvalidPagination_throwsWithoutCallingUseCase() {
        assertThrows(InvalidPaginationException.class, () -> restaurantHandler.listRestaurants(-1, 10));
        verifyNoInteractions(listRestaurantsServicePort);
    }
}
