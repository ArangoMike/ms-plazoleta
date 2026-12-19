package com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.repository;

import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.infrastructure.out.jpa.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface IOrderRepository extends JpaRepository<OrderEntity, Long> {
    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<OrderStatus> statuses);

    Page<OrderEntity> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "dishes")
    Optional<OrderEntity> findWithDishesById(Long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE OrderEntity o
            SET o.employeeId = :employeeId, o.status = :newStatus
            WHERE o.id = :orderId AND o.status = :expectedStatus AND o.employeeId IS NULL
            """)
    int assignEmployee(@Param("orderId") Long orderId,
                       @Param("employeeId") Long employeeId,
                       @Param("expectedStatus") OrderStatus expectedStatus,
                       @Param("newStatus") OrderStatus newStatus);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE OrderEntity o
            SET o.status = :newStatus, o.securityPin = :securityPin
            WHERE o.id = :orderId AND o.status = :expectedStatus AND o.employeeId = :employeeId
            """)
    int markReady(@Param("orderId") Long orderId,
                  @Param("employeeId") Long employeeId,
                  @Param("securityPin") String securityPin,
                  @Param("expectedStatus") OrderStatus expectedStatus,
                  @Param("newStatus") OrderStatus newStatus);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE OrderEntity o
            SET o.status = :newStatus, o.securityPin = NULL
            WHERE o.id = :orderId AND o.status = :expectedStatus AND o.securityPin = :securityPin
            """)
    int deliver(@Param("orderId") Long orderId,
                @Param("securityPin") String securityPin,
                @Param("expectedStatus") OrderStatus expectedStatus,
                @Param("newStatus") OrderStatus newStatus);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE OrderEntity o
            SET o.status = :newStatus
            WHERE o.id = :orderId AND o.status = :expectedStatus AND o.customerId = :customerId
            """)
    int cancel(@Param("orderId") Long orderId,
               @Param("customerId") Long customerId,
               @Param("expectedStatus") OrderStatus expectedStatus,
               @Param("newStatus") OrderStatus newStatus);
}
