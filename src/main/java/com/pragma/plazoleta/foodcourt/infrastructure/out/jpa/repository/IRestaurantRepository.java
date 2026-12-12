package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRestaurantRepository extends JpaRepository<RestaurantEntity, Long> {
    boolean existsByNit(String nit);
}