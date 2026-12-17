package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
                List.of(new OrderDish(1L, 2), new OrderDish(2L, 1)));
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
}
