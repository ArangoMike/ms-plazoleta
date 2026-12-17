package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long employeeId;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private List<OrderDish> dishes;

    public void validateDishes() {
        if (hasNoDishes()) {
            throw new EmptyOrderException();
        }
        if (hasInvalidQuantities()) {
            throw new InvalidOrderQuantityException();
        }
        if (hasRepeatedDishes()) {
            throw new RepeatedOrderDishException();
        }
    }

    public Set<Long> dishIds() {
        return dishes.stream().map(OrderDish::dishId).collect(Collectors.toSet());
    }

    public void place(Long customerId, LocalDateTime createdAt) {
        this.id = null;
        this.customerId = customerId;
        this.employeeId = null;
        this.status = OrderStatus.PENDING;
        this.createdAt = createdAt;
    }

    private boolean hasNoDishes() {
        return dishes == null || dishes.isEmpty();
    }

    private boolean hasInvalidQuantities() {
        return dishes.stream().anyMatch(OrderDish::hasInvalidQuantity);
    }

    private boolean hasRepeatedDishes() {
        return dishIds().size() != dishes.size();
    }
}
