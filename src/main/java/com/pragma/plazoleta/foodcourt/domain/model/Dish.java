package com.pragma.plazoleta.foodcourt.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Dish {
    private Long id;
    private String name;
    private Integer price;
    private String description;
    private String imageUrl;
    private Long categoryId;
    private Long restaurantId;
    private Boolean active;

    public boolean hasValidPrice() {
        return price != null && price > 0;
    }

    public boolean hasValidDescription() {
        return description != null && !description.isBlank();
    }

    public boolean hasStatus(boolean expectedActive) {
        return Boolean.valueOf(expectedActive).equals(active);
    }

    public void changeStatus(boolean active) {
        this.active = active;
    }

    public void applyUpdate(DishUpdate update) {
        if (update.price() != null) {
            this.price = update.price();
        }
        if (update.description() != null) {
            this.description = update.description().trim();
        }
    }
}