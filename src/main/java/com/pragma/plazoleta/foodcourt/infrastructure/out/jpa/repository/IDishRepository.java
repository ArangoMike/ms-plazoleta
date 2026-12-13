package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.DishEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDishRepository extends JpaRepository<DishEntity, Long> {

    boolean existsByRestaurantIdAndNameIgnoreCase(Long restaurantId, String name);
}