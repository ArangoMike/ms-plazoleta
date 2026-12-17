package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface IOrderRepository extends JpaRepository<OrderEntity, Long> {

    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<OrderStatus> statuses);
}
