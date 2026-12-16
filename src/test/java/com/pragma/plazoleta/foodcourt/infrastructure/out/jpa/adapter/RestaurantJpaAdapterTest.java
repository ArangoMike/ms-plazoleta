package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantJpaAdapterTest {

    @Mock
    private IRestaurantRepository restaurantRepository;
    @Mock
    private IRestaurantEntityMapper restaurantEntityMapper;
    @InjectMocks
    private RestaurantJpaAdapter restaurantJpaAdapter;

    @Test
    void findAllOrderedByName_requestsPageSortedByNameIgnoringCaseThenById() {
        RestaurantEntity entity = new RestaurantEntity();
        Restaurant restaurant = new Restaurant();
        Page<RestaurantEntity> page = new PageImpl<>(List.of(entity), Pageable.ofSize(5).withPage(1), 6);
        when(restaurantRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(restaurantEntityMapper.toRestaurant(entity)).thenReturn(restaurant);

        PageResult<Restaurant> result = restaurantJpaAdapter.findAllOrderedByName(new Pagination(1, 5));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(restaurantRepository).findAll(captor.capture());
        Pageable pageable = captor.getValue();
        assertEquals(1, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        Sort.Order byName = pageable.getSort().getOrderFor("name");
        Sort.Order byId = pageable.getSort().getOrderFor("id");
        assertTrue(byName != null && byName.isAscending() && byName.isIgnoreCase());
        assertTrue(byId != null && byId.isAscending());

        assertEquals(List.of(restaurant), result.content());
        assertEquals(1, result.page());
        assertEquals(5, result.size());
        assertEquals(6, result.totalElements());
        assertEquals(2, result.totalPages());
    }

    @Test
    void findAllOrderedByName_whenNoRestaurants_returnsEmptyPage() {
        when(restaurantRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), Pageable.ofSize(10), 0));

        PageResult<Restaurant> result = restaurantJpaAdapter.findAllOrderedByName(new Pagination(0, 10));

        assertTrue(result.content().isEmpty());
        assertEquals(0, result.totalElements());
        assertEquals(0, result.totalPages());
    }
}
