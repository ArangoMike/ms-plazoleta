package com.pragma.plazoleta.foodcourt.domain.model;

public record OrderDish(Long dishId, Integer quantity) {

    public boolean hasInvalidQuantity() {
        return quantity == null || quantity <= 0;
    }
}
