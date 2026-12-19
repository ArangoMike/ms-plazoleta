package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.DishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderDishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IOrderRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderJpaAdapterTest {

    @Mock
    private IOrderRepository orderRepository;
    @Mock
    private IRestaurantRepository restaurantRepository;
    @Mock
    private IDishRepository dishRepository;
    @Mock
    private IOrderEntityMapper orderEntityMapper;
    @InjectMocks
    private OrderJpaAdapter orderJpaAdapter;

    @Test
    void saveOrder_linksRestaurantAndDishesBeforeSaving() {
        Order order = new Order(null, 7L, 10L, null, OrderStatus.PENDING, LocalDateTime.of(2026, 12, 16, 15, 30),
                List.of(new OrderDish(1L, 2), new OrderDish(2L, 1)), null);
        OrderEntity entity = new OrderEntity();
        RestaurantEntity restaurant = new RestaurantEntity();
        DishEntity firstDish = new DishEntity();
        DishEntity secondDish = new DishEntity();
        Order saved = new Order();
        when(orderEntityMapper.toEntity(order)).thenReturn(entity);
        when(restaurantRepository.getReferenceById(10L)).thenReturn(restaurant);
        when(dishRepository.getReferenceById(1L)).thenReturn(firstDish);
        when(dishRepository.getReferenceById(2L)).thenReturn(secondDish);
        when(orderRepository.save(entity)).thenReturn(entity);
        when(orderEntityMapper.toOrder(entity)).thenReturn(saved);

        Order result = orderJpaAdapter.saveOrder(order);

        assertSame(saved, result);
        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository).save(captor.capture());
        OrderEntity toSave = captor.getValue();
        assertSame(restaurant, toSave.getRestaurant());
        List<OrderDishEntity> dishes = toSave.getDishes();
        assertEquals(2, dishes.size());
        assertSame(firstDish, dishes.get(0).getDish());
        assertEquals(2, dishes.get(0).getQuantity());
        assertSame(secondDish, dishes.get(1).getDish());
        assertEquals(1, dishes.get(1).getQuantity());
        assertTrue(dishes.stream().allMatch(dish -> dish.getOrder() == toSave));
    }

    @Test
    void existsByCustomerIdAndStatusIn_delegatesToRepository() {
        Set<OrderStatus> statuses = OrderStatus.inProgress();
        when(orderRepository.existsByCustomerIdAndStatusIn(7L, statuses)).thenReturn(true);

        assertTrue(orderJpaAdapter.existsByCustomerIdAndStatusIn(7L, statuses));
    }

    @Test
    void findByRestaurantIdAndStatus_requestsPageSortedFromOldestToNewestAndMapsOrders() {
        OrderEntity entity = new OrderEntity();
        Order order = new Order();
        when(orderRepository.findByRestaurantIdAndStatus(eq(10L), eq(OrderStatus.PENDING), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(entity), Pageable.ofSize(5).withPage(1), 6));
        when(orderEntityMapper.toOrder(entity)).thenReturn(order);

        PageResult<Order> result = orderJpaAdapter.findByRestaurantIdAndStatus(10L, OrderStatus.PENDING,
                new Pagination(1, 5));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findByRestaurantIdAndStatus(eq(10L), eq(OrderStatus.PENDING), captor.capture());
        Pageable pageable = captor.getValue();
        assertEquals(1, pageable.getPageNumber());
        assertEquals(5, pageable.getPageSize());
        List<Sort.Order> sortOrders = pageable.getSort().toList();
        assertEquals(2, sortOrders.size());
        assertEquals("createdAt", sortOrders.get(0).getProperty());
        assertTrue(sortOrders.get(0).isAscending());
        assertEquals("id", sortOrders.get(1).getProperty());
        assertTrue(sortOrders.get(1).isAscending());

        assertEquals(List.of(order), result.content());
        assertEquals(1, result.page());
        assertEquals(5, result.size());
        assertEquals(6, result.totalElements());
        assertEquals(2, result.totalPages());
    }

    @Test
    void findById_loadsTheOrderWithItsDishesAndMapsIt() {
        OrderEntity entity = new OrderEntity();
        Order order = new Order();
        when(orderRepository.findWithDishesById(1L)).thenReturn(Optional.of(entity));
        when(orderEntityMapper.toOrder(entity)).thenReturn(order);

        assertEquals(Optional.of(order), orderJpaAdapter.findById(1L));
    }

    @Test
    void findById_whenMissing_returnsEmpty() {
        when(orderRepository.findWithDishesById(1L)).thenReturn(Optional.empty());

        assertTrue(orderJpaAdapter.findById(1L).isEmpty());
    }

    @Test
    void assignEmployeeIfPending_updatesOnlyPendingOrdersAndReportsWhetherARowChanged() {
        when(orderRepository.assignEmployee(1L, 15L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION))
                .thenReturn(1, 0);

        assertTrue(orderJpaAdapter.assignEmployeeIfPending(1L, 15L));
        assertFalse(orderJpaAdapter.assignEmployeeIfPending(1L, 15L));
    }

    @Test
    void markReadyIfInPreparation_updatesOnlyOrdersInPreparationOfTheEmployee() {
        when(orderRepository.markReady(1L, 15L, "482913", OrderStatus.IN_PREPARATION, OrderStatus.READY))
                .thenReturn(1, 0);

        assertTrue(orderJpaAdapter.markReadyIfInPreparation(1L, 15L, "482913"));
        assertFalse(orderJpaAdapter.markReadyIfInPreparation(1L, 15L, "482913"));
    }

    @Test
    void deliverIfReady_updatesOnlyReadyOrdersWithTheSamePin() {
        when(orderRepository.deliver(1L, "482913", OrderStatus.READY, OrderStatus.DELIVERED)).thenReturn(1, 0);

        assertTrue(orderJpaAdapter.deliverIfReady(1L, "482913"));
        assertFalse(orderJpaAdapter.deliverIfReady(1L, "482913"));
    }

    @Test
    void cancelIfPending_updatesOnlyPendingOrdersOfTheCustomer() {
        when(orderRepository.cancel(1L, 7L, OrderStatus.PENDING, OrderStatus.CANCELLED)).thenReturn(1, 0);

        assertTrue(orderJpaAdapter.cancelIfPending(1L, 7L));
        assertFalse(orderJpaAdapter.cancelIfPending(1L, 7L));
    }
}
