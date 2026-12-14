package com.pragma.plazoleta.foodcourt.domain.model;

public record DishUpdate(Integer price, String description) {

    public boolean hasChanges() {
        return price != null || description != null;
    }
}