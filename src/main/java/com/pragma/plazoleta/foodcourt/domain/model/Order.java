package com.pragma.plazoleta.foodcourt.domain.model;

import com.pragma.plazoleta.foodcourt.domain.exception.EmptyOrderException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderQuantityException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidSecurityPinException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotAssignedToEmployeeException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.plazoleta.foodcourt.domain.exception.RepeatedOrderDishException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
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
    private String securityPin;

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

    public boolean belongsTo(Long restaurantId) {
        return this.restaurantId != null && this.restaurantId.equals(restaurantId);
    }

    public void assignTo(Long employeeId) {
        if (this.employeeId != null) {
            throw new OrderAlreadyAssignedException();
        }
        if (status != OrderStatus.PENDING) {
            throw new OrderNotPendingException();
        }
        this.employeeId = employeeId;
        this.status = OrderStatus.IN_PREPARATION;
    }

    public void markReady(Long employeeId, String securityPin) {
        if (!isAssignedTo(employeeId)) {
            throw new OrderNotAssignedToEmployeeException();
        }
        if (status != OrderStatus.IN_PREPARATION) {
            throw new OrderNotInPreparationException();
        }
        this.status = OrderStatus.READY;
        this.securityPin = securityPin;
    }

    public void deliver(String securityPin) {
        if (status != OrderStatus.READY) {
            throw new OrderNotReadyException();
        }
        if (!matchesSecurityPin(securityPin)) {
            throw new InvalidSecurityPinException();
        }
        this.status = OrderStatus.DELIVERED;
        this.securityPin = null;
    }

    public void cancel(Long customerId) {
        if (!belongsToCustomer(customerId)) {
            throw new OrderNotFromCustomerException();
        }
        if (status != OrderStatus.PENDING) {
            throw new OrderCannotBeCancelledException();
        }
        this.status = OrderStatus.CANCELLED;
    }

    public boolean belongsToCustomer(Long customerId) {
        return this.customerId != null && this.customerId.equals(customerId);
    }

    public boolean isAssignedTo(Long employeeId) {
        return this.employeeId != null && this.employeeId.equals(employeeId);
    }

    private boolean matchesSecurityPin(String candidate) {
        return securityPin != null && candidate != null
                && MessageDigest.isEqual(securityPin.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8));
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
