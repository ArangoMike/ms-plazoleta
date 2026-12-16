package com.pragma.plazoleta.foodcourt.domain.model;

public record MenuDish(
        Long id,
        String name,
        String description,
        Integer price,
        String imageUrl,
        Category category) {
}
