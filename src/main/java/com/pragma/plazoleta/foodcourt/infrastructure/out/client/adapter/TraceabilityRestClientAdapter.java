package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatusChange;
import com.pragma.plazoleta.foodcourt.domain.spi.ITraceabilityPort;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.TraceabilityServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.TraceClientRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class TraceabilityRestClientAdapter implements ITraceabilityPort {

    private static final String TRACES_PATH = "/api/v1/traces";

    private final RestClient traceabilityRestClient;

    @Override
    public void registerStatusChange(OrderStatusChange statusChange) {
        try {
            traceabilityRestClient.post()
                    .uri(TRACES_PATH)
                    .body(toRequest(statusChange))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new TraceabilityServiceUnavailableException(ex);
        }
    }

    private TraceClientRequestDto toRequest(OrderStatusChange change) {
        return new TraceClientRequestDto(change.orderId(), change.customerId(), change.restaurantId(),
                change.ownerId(), change.employeeId(), nameOf(change.previousStatus()), nameOf(change.newStatus()),
                change.changedAt());
    }

    private String nameOf(OrderStatus status) {
        return status == null ? null : status.name();
    }
}