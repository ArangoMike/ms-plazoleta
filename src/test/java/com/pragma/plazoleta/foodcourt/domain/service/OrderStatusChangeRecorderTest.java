package com.pragma.plazoleta.foodcourt.domain.service;

import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.Order;
import com.pragma.plazoleta.foodcourt.domain.model.OrderDish;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.model.Restaurant;
import com.pragma.plazoleta.foodcourt.domain.spi.IRestaurantPersistencePort;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderStatusChangeRecorderTest {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final Instant NOW = Instant.parse("2026-12-19T17:30:00Z");
    private static final Long RESTAURANT_ID = 10L;
    private static final Long OWNER_ID = 2L;
    private static final Long CUSTOMER_ID = 7L;
    private static final Long EMPLOYEE_ID = 15L;

    @Mock
    private ITraceabilityPort traceabilityPort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    private OrderStatusChangeRecorder recorder;

    @BeforeEach
    void setUp() {
        recorder = new OrderStatusChangeRecorder(traceabilityPort, restaurantPersistencePort, Clock.fixed(NOW, ZONE));
    }

    @Test
    void record_sendsTheChangeWithTheRestaurantOwnerAndTheCurrentInstant() {
        givenRestaurantOwnedBy(OWNER_ID);
        Order order = order(OrderStatus.IN_PREPARATION, LocalDateTime.of(2026, 12, 19, 12, 0));

        recorder.record(order, OrderStatus.PENDING, EMPLOYEE_ID);

        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(1L, CUSTOMER_ID, RESTAURANT_ID, OWNER_ID,
                EMPLOYEE_ID, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, NOW));
    }

    @Test
    void recordCreation_usesTheOrderCreationTimeInTheClockZone() {
        givenRestaurantOwnedBy(OWNER_ID);
        Order order = order(OrderStatus.PENDING, LocalDateTime.of(2026, 12, 19, 12, 0));

        recorder.recordCreation(order);

        verify(traceabilityPort).registerStatusChange(new OrderStatusChange(1L, CUSTOMER_ID, RESTAURANT_ID, OWNER_ID,
                null, null, OrderStatus.PENDING, Instant.parse("2026-12-19T17:00:00Z")));
    }

    @Test
    void record_whenRestaurantDoesNotExist_throwsRestaurantNotFoundWithoutTracing() {
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.empty());
        Order order = order(OrderStatus.CANCELLED, LocalDateTime.of(2026, 12, 19, 12, 0));

        assertThrows(RestaurantNotFoundException.class, () -> recorder.record(order, OrderStatus.PENDING, null));
        verifyNoInteractions(traceabilityPort);
    }

    private void givenRestaurantOwnedBy(Long ownerId) {
        when(restaurantPersistencePort.findById(RESTAURANT_ID)).thenReturn(Optional.of(
                new Restaurant(RESTAURANT_ID, "La Fonda", "900123456", "Cra 1", "3001112233",
                        "https://example.com/l.png", ownerId)));
    }

    private Order order(OrderStatus status, LocalDateTime createdAt) {
        return new Order(1L, CUSTOMER_ID, RESTAURANT_ID, EMPLOYEE_ID, status, createdAt,
                List.of(new OrderDish(3L, 2)), null);
    }
}
