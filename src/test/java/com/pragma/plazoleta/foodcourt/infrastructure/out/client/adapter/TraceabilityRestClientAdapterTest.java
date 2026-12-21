package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.TraceabilityServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class TraceabilityRestClientAdapterTest {

    private static final String BASE_URL = "http://traceability";
    private static final String TRACES_URL = BASE_URL + "/api/v1/traces";
    private static final Instant CHANGED_AT = Instant.parse("2026-12-19T17:05:30Z");

    private MockRestServiceServer server;
    private TraceabilityRestClientAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new TraceabilityRestClientAdapter(builder.build());
    }

    @Test
    void registerStatusChange_postsEveryFieldOfTheChange() {
        server.expect(requestTo(TRACES_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.customerId").value(7))
                .andExpect(jsonPath("$.restaurantId").value(10))
                .andExpect(jsonPath("$.ownerId").value(2))
                .andExpect(jsonPath("$.employeeId").value(15))
                .andExpect(jsonPath("$.previousStatus").value("PENDING"))
                .andExpect(jsonPath("$.newStatus").value("IN_PREPARATION"))
                .andExpect(jsonPath("$.changedAt").value("2026-12-19T17:05:30Z"))
                .andRespond(withStatus(HttpStatus.CREATED));

        assertDoesNotThrow(() -> adapter.registerStatusChange(new OrderStatusChange(1L, 7L, 10L, 2L, 15L,
                OrderStatus.PENDING, OrderStatus.IN_PREPARATION, CHANGED_AT)));
        server.verify();
    }

    @Test
    void registerStatusChange_ofANewOrder_sendsNoPreviousStatusNorEmployee() {
        server.expect(requestTo(TRACES_URL))
                .andExpect(jsonPath("$.previousStatus").doesNotExist())
                .andExpect(jsonPath("$.employeeId").doesNotExist())
                .andExpect(jsonPath("$.newStatus").value("PENDING"))
                .andRespond(withStatus(HttpStatus.CREATED));

        adapter.registerStatusChange(new OrderStatusChange(1L, 7L, 10L, 2L, null, null, OrderStatus.PENDING, CHANGED_AT));
        server.verify();
    }

    @Test
    void registerStatusChange_whenTraceabilityFails_throwsServiceUnavailable() {
        server.expect(requestTo(TRACES_URL)).andRespond(withServerError());

        OrderStatusChange change = new OrderStatusChange(1L, 7L, 10L, 2L, null, null, OrderStatus.PENDING, CHANGED_AT);
        assertThrows(TraceabilityServiceUnavailableException.class, () -> adapter.registerStatusChange(change));
    }
}
