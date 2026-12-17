package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderDishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IOrderRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IRestaurantRepository restaurantRepository;
    private final IDishRepository dishRepository;
    private final IOrderEntityMapper orderEntityMapper;

    @Override
    public Order saveOrder(Order order) {
        OrderEntity entity = orderEntityMapper.toEntity(order);
        entity.setRestaurant(restaurantRepository.getReferenceById(order.getRestaurantId()));
        order.getDishes().forEach(dish -> entity.addDish(toOrderDishEntity(dish)));
        return orderEntityMapper.toOrder(orderRepository.save(entity));
    }

    @Override
    public boolean existsByCustomerIdAndStatusIn(Long customerId, Set<OrderStatus> statuses) {
        return orderRepository.existsByCustomerIdAndStatusIn(customerId, statuses);
    }

    private OrderDishEntity toOrderDishEntity(OrderDish dish) {
        OrderDishEntity entity = new OrderDishEntity();
        entity.setDish(dishRepository.getReferenceById(dish.dishId()));
        entity.setQuantity(dish.quantity());
        return entity;
    }
}
