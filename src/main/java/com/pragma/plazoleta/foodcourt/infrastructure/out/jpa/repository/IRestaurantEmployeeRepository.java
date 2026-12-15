package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.RestaurantEmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRestaurantEmployeeRepository extends JpaRepository<RestaurantEmployeeEntity, Long> {
}