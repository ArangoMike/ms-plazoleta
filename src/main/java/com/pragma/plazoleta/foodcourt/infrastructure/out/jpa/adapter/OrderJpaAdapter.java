package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.PageResult;
import com.pragma.plazoleta.foodcourt.domain.model.Pagination;
import com.pragma.plazoleta.foodcourt.domain.spi.IOrderPersistencePort;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderDishEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IDishRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IOrderRepository;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private static final Sort OLDEST_FIRST = Sort.by(
            Sort.Order.asc("createdAt"),
            Sort.Order.asc("id"));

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

    @Override
    public PageResult<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status,
                                                         Pagination pagination) {
        Page<OrderEntity> page = orderRepository.findByRestaurantIdAndStatus(restaurantId, status,
                PageRequest.of(pagination.page(), pagination.size(), OLDEST_FIRST));
        return new PageResult<>(
                page.getContent().stream().map(orderEntityMapper::toOrder).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public Optional<Order> findById(Long orderId) {
        return orderRepository.findWithDishesById(orderId).map(orderEntityMapper::toOrder);
    }

    @Override
    public boolean assignEmployeeIfPending(Long orderId, Long employeeId) {
        return orderRepository.assignEmployee(orderId, employeeId,
                OrderStatus.PENDING, OrderStatus.IN_PREPARATION) == 1;
    }

    @Override
    public boolean markReadyIfInPreparation(Long orderId, Long employeeId, String securityPin) {
        return orderRepository.markReady(orderId, employeeId, securityPin,
                OrderStatus.IN_PREPARATION, OrderStatus.READY) == 1;
    }

    @Override
    public boolean deliverIfReady(Long orderId, String securityPin) {
        return orderRepository.deliver(orderId, securityPin, OrderStatus.READY, OrderStatus.DELIVERED) == 1;
    }

    @Override
    public boolean cancelIfPending(Long orderId, Long customerId) {
        return orderRepository.cancel(orderId, customerId, OrderStatus.PENDING, OrderStatus.CANCELLED) == 1;
    }

    private OrderDishEntity toOrderDishEntity(OrderDish dish) {
        OrderDishEntity entity = new OrderDishEntity();
        entity.setDish(dishRepository.getReferenceById(dish.dishId()));
        entity.setQuantity(dish.quantity());
        return entity;
    }
}
