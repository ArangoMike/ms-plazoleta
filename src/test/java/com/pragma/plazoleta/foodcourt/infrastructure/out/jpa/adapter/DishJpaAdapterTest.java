package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Category;
import com.pragma.plazoleta.foodcourt.domain.model.Dish;
import com.pragma.plazoleta.foodcourt.domain.model.MenuDish;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.DishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IDishEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DishJpaAdapterTest {

    private static final Long RESTAURANT_ID = 10L;
    private static final Long CATEGORY_ID = 3L;

    @Mock
    private IDishRepository dishRepository;
    @Mock
    private IDishEntityMapper dishEntityMapper;
    @InjectMocks
    private DishJpaAdapter dishJpaAdapter;

    @Test
    void findActiveByRestaurant_withoutCategory_requestsActiveDishesSortedByCategoryNameThenNameThenId() {
        DishEntity entity = new DishEntity();
        MenuDish menuDish = new MenuDish(1L, "Bandeja paisa", "Plato típico", 35000,
                "https://example.com/1.png", new Category(CATEGORY_ID, "Típicos"));
        when(dishRepository.findByRestaurantIdAndActiveTrue(eq(RESTAURANT_ID), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity), Pageable.ofSize(5).withPage(1), 6));
        when(dishEntityMapper.toMenuDish(entity)).thenReturn(menuDish);

        PageResult<MenuDish> result = dishJpaAdapter.findActiveByRestaurant(RESTAURANT_ID, null, new Pagination(1, 5));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(dishRepository).findByRestaurantIdAndActiveTrue(eq(RESTAURANT_ID), captor.capture());
        verify(dishRepository, never()).findByRestaurantIdAndCategoryIdAndActiveTrue(anyLong(), anyLong(), any());
        Pageable pageable = captor.getValue();
        assertEquals(1, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        List<Sort.Order> orders = pageable.getSort().toList();
        assertEquals(3, orders.size());
        assertOrder(orders.get(0), "category.name", true);
        assertOrder(orders.get(1), "name", true);
        assertOrder(orders.get(2), "id", false);

        assertEquals(List.of(menuDish), result.content());
        assertEquals(1, result.page());
        assertEquals(5, result.size());
        assertEquals(6, result.totalElements());
        assertEquals(2, result.totalPages());
    }

    @Test
    void findActiveByRestaurant_withCategory_requestsActiveDishesOfThatCategory() {
        when(dishRepository.findByRestaurantIdAndCategoryIdAndActiveTrue(
                eq(RESTAURANT_ID), eq(CATEGORY_ID), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), Pageable.ofSize(10), 0));

        PageResult<MenuDish> result = dishJpaAdapter.findActiveByRestaurant(
                RESTAURANT_ID, CATEGORY_ID, new Pagination(0, 10));

        verify(dishRepository, never()).findByRestaurantIdAndActiveTrue(anyLong(), any());
        assertTrue(result.content().isEmpty());
        assertEquals(0, result.totalElements());
        assertEquals(0, result.totalPages());
    }

    @Test
    void findAllByIds_mapsEveryEntityFound() {
        DishEntity entity = new DishEntity();
        Dish dish = new Dish();
        when(dishRepository.findAllById(Set.of(1L))).thenReturn(List.of(entity));
        when(dishEntityMapper.toDish(entity)).thenReturn(dish);

        assertEquals(List.of(dish), dishJpaAdapter.findAllByIds(Set.of(1L)));
    }

    private void assertOrder(Sort.Order order, String property, boolean ignoreCase) {
        assertNotNull(order);
        assertEquals(property, order.getProperty());
        assertTrue(order.isAscending());
        assertEquals(ignoreCase, order.isIgnoreCase());
    }
}
