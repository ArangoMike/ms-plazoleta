package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDetailResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerHasOrderInProgressException;
import com.pragma.plazoleta.foodcourt.domain.exception.EmployeeNotAssignedToRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderDishesException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidSecurityPinException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderAlreadyAssignedException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderCannotBeCancelledException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotAssignedToEmployeeException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromCustomerException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotFromEmployeeRestaurantException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotInPreparationException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotPendingException;
import com.pragma.plazoleta.foodcourt.domain.exception.OrderNotReadyException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.domain.model.OrderStatus;
import com.pragma.plazoleta.foodcourt.infrastructure.configuration.SecurityConfiguration;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.MessagingServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderRestController.class)
@Import(SecurityConfiguration.class)
class OrderRestControllerSecurityTest {

    private static final String ORDERS_URL = "/api/v1/orders";
    private static final String ASSIGNMENT_URL = "/api/v1/orders/{orderId}/assignment";
    private static final String READY_URL = "/api/v1/orders/{orderId}/ready";
    private static final String DELIVERY_URL = "/api/v1/orders/{orderId}/delivery";
    private static final String CANCELLATION_URL = "/api/v1/orders/{orderId}/cancellation";
    private static final String VALID_PIN_JSON = """
            { "securityPin": "482913" }
            """;
    private static final String VALID_ORDER_JSON = """
            {
              "restaurantId": 10,
              "dishes": [ { "dishId": 1, "quantity": 2 } ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IOrderHandler orderHandler;

    @Test
    void createOrder_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createOrder_withOwnerRole_returns403() throws Exception {
        mockMvc.perform(post(ORDERS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ORDER_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createOrder_withCustomerRole_returns201WithPendingOrder() throws Exception {
        when(orderHandler.createOrder(any(OrderRequestDto.class))).thenReturn(new OrderResponseDto(
                1L, 10L, "PENDING", LocalDateTime.of(2026, 12, 16, 15, 30),
                List.of(new OrderDishResponseDto(1L, 2))));

        asCustomer(VALID_ORDER_JSON)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.restaurantId").value(10))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.dishes[0].dishId").value(1))
                .andExpect(jsonPath("$.dishes[0].quantity").value(2))
                .andExpect(jsonPath("$.customerId").doesNotExist());
    }

    @Test
    void createOrder_withEmptyDishes_returns400() throws Exception {
        asCustomer("""
                { "restaurantId": 10, "dishes": [] }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.dishes").exists());
        verify(orderHandler, never()).createOrder(any());
    }

    @Test
    void createOrder_withZeroQuantity_returns400() throws Exception {
        asCustomer("""
                { "restaurantId": 10, "dishes": [ { "dishId": 1, "quantity": 0 } ] }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$['dishes[0].quantity']").exists());
        verify(orderHandler, never()).createOrder(any());
    }

    @Test
    void createOrder_withoutRestaurant_returns400() throws Exception {
        asCustomer("""
                { "dishes": [ { "dishId": 1, "quantity": 1 } ] }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.restaurantId").exists());
        verify(orderHandler, never()).createOrder(any());
    }

    @Test
    void createOrder_whenRestaurantDoesNotExist_returns404() throws Exception {
        when(orderHandler.createOrder(any(OrderRequestDto.class))).thenThrow(new RestaurantNotFoundException());

        asCustomer(VALID_ORDER_JSON).andExpect(status().isNotFound());
    }

    @Test
    void createOrder_withInvalidDishes_returns400() throws Exception {
        when(orderHandler.createOrder(any(OrderRequestDto.class))).thenThrow(new InvalidOrderDishesException());

        asCustomer(VALID_ORDER_JSON).andExpect(status().isBadRequest());
    }

    @Test
    void createOrder_whenCustomerHasOrderInProgress_returns409() throws Exception {
        when(orderHandler.createOrder(any(OrderRequestDto.class)))
                .thenThrow(new CustomerHasOrderInProgressException());

        asCustomer(VALID_ORDER_JSON)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya tienes un pedido en proceso"));
    }

    @Test
    void listRestaurantOrders_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(ORDERS_URL).param("status", "PENDING"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listRestaurantOrders_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(get(ORDERS_URL).param("status", "PENDING")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void listRestaurantOrders_withEmployeeRole_returns200WithAllOrderFields() throws Exception {
        when(orderHandler.listRestaurantOrders(OrderStatus.PENDING, 0, 10)).thenReturn(new PageResponseDto<>(
                List.of(new OrderDetailResponseDto(1L, 7L, 10L, null, "PENDING",
                        LocalDateTime.of(2026, 12, 17, 12, 0), List.of(new OrderDishResponseDto(3L, 2)))),
                0, 10, 1, 1));

        asEmployee(get(ORDERS_URL).param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].customerId").value(7))
                .andExpect(jsonPath("$.content[0].restaurantId").value(10))
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.content[0].dishes[0].dishId").value(3))
                .andExpect(jsonPath("$.content[0].dishes[0].quantity").value(2))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listRestaurantOrders_withoutStatus_returns400() throws Exception {
        asEmployee(get(ORDERS_URL))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'status' es obligatorio"));
        verify(orderHandler, never()).listRestaurantOrders(any(), anyInt(), anyInt());
    }

    @Test
    void listRestaurantOrders_withUnknownStatus_returns400() throws Exception {
        asEmployee(get(ORDERS_URL).param("status", "COOKING"))
                .andExpect(status().isBadRequest());
        verify(orderHandler, never()).listRestaurantOrders(any(), anyInt(), anyInt());
    }

    @Test
    void listRestaurantOrders_whenEmployeeHasNoRestaurant_returns403() throws Exception {
        when(orderHandler.listRestaurantOrders(OrderStatus.READY, 0, 10))
                .thenThrow(new EmployeeNotAssignedToRestaurantException());

        asEmployee(get(ORDERS_URL).param("status", "READY"))
                .andExpect(status().isForbidden());
    }

    @Test
    void assignOrder_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(ASSIGNMENT_URL, 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void assignOrder_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(patch(ASSIGNMENT_URL, 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
        verify(orderHandler, never()).assignOrder(any());
    }

    @Test
    void assignOrder_withEmployeeRole_returns200WithOrderInPreparation() throws Exception {
        when(orderHandler.assignOrder(1L)).thenReturn(new OrderDetailResponseDto(1L, 7L, 10L, 15L,
                "IN_PREPARATION", LocalDateTime.of(2026, 12, 17, 12, 0), List.of(new OrderDishResponseDto(3L, 2))));

        asEmployee(patch(ASSIGNMENT_URL, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.employeeId").value(15))
                .andExpect(jsonPath("$.status").value("IN_PREPARATION"));
    }

    @Test
    void assignOrder_whenOrderDoesNotExist_returns404() throws Exception {
        when(orderHandler.assignOrder(1L)).thenThrow(new OrderNotFoundException());

        asEmployee(patch(ASSIGNMENT_URL, 1L)).andExpect(status().isNotFound());
    }

    @Test
    void assignOrder_whenOrderIsFromAnotherRestaurant_returns403() throws Exception {
        when(orderHandler.assignOrder(1L)).thenThrow(new OrderNotFromEmployeeRestaurantException());

        asEmployee(patch(ASSIGNMENT_URL, 1L)).andExpect(status().isForbidden());
    }

    @Test
    void assignOrder_whenOrderIsNotPending_returns409() throws Exception {
        when(orderHandler.assignOrder(1L)).thenThrow(new OrderNotPendingException());

        asEmployee(patch(ASSIGNMENT_URL, 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Solo se pueden asignar pedidos en estado pendiente"));
    }

    @Test
    void assignOrder_whenAlreadyAssigned_returns409() throws Exception {
        when(orderHandler.assignOrder(1L)).thenThrow(new OrderAlreadyAssignedException());

        asEmployee(patch(ASSIGNMENT_URL, 1L)).andExpect(status().isConflict());
    }

    @Test
    void assignOrder_withNonNumericId_returns400() throws Exception {
        asEmployee(patch(ASSIGNMENT_URL, "abc")).andExpect(status().isBadRequest());
        verify(orderHandler, never()).assignOrder(any());
    }

    @Test
    void markOrderReady_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(READY_URL, 1L)).andExpect(status().isUnauthorized());
    }

    @Test
    void markOrderReady_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(patch(READY_URL, 1L).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden());
        verify(orderHandler, never()).markOrderReady(any());
    }

    @Test
    void markOrderReady_byAssignedEmployee_returns200WithReadyOrderAndNoPin() throws Exception {
        when(orderHandler.markOrderReady(1L)).thenReturn(new OrderDetailResponseDto(1L, 7L, 10L, 15L,
                "READY", LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2))));

        asEmployee(patch(READY_URL, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.securityPin").doesNotExist());
    }

    @Test
    void markOrderReady_byAnotherEmployee_returns403() throws Exception {
        when(orderHandler.markOrderReady(1L)).thenThrow(new OrderNotAssignedToEmployeeException());

        asEmployee(patch(READY_URL, 1L))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Solo el empleado asignado al pedido puede marcarlo como listo"));
    }

    @Test
    void markOrderReady_whenNotInPreparation_returns409() throws Exception {
        when(orderHandler.markOrderReady(1L)).thenThrow(new OrderNotInPreparationException());

        asEmployee(patch(READY_URL, 1L)).andExpect(status().isConflict());
    }

    @Test
    void markOrderReady_whenOrderDoesNotExist_returns404() throws Exception {
        when(orderHandler.markOrderReady(1L)).thenThrow(new OrderNotFoundException());

        asEmployee(patch(READY_URL, 1L)).andExpect(status().isNotFound());
    }

    @Test
    void markOrderReady_whenSmsCannotBeSent_returns503() throws Exception {
        when(orderHandler.markOrderReady(1L))
                .thenThrow(new MessagingServiceUnavailableException(new RuntimeException("down")));

        asEmployee(patch(READY_URL, 1L))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("No fue posible notificar al cliente por SMS, intente de nuevo"));
    }

    @Test
    void deliverOrder_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(DELIVERY_URL, 1L).contentType(MediaType.APPLICATION_JSON).content(VALID_PIN_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deliverOrder_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(patch(DELIVERY_URL, 1L)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_PIN_JSON))
                .andExpect(status().isForbidden());

        verify(orderHandler, never()).deliverOrder(any(), any());
    }

    @Test
    void deliverOrder_withMatchingPin_returns200WithDeliveredOrder() throws Exception {
        when(orderHandler.deliverOrder(any(), any())).thenReturn(new OrderDetailResponseDto(1L, 7L, 10L, 15L,
                "DELIVERED", LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2))));

        deliver(VALID_PIN_JSON)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"))
                .andExpect(jsonPath("$.securityPin").doesNotExist());
    }

    @Test
    void deliverOrder_withoutPin_returns400() throws Exception {
        deliver("{}").andExpect(status().isBadRequest());

        verify(orderHandler, never()).deliverOrder(any(), any());
    }

    @Test
    void deliverOrder_withPinThatIsNotSixDigits_returns400() throws Exception {
        deliver("""
                { "securityPin": "12ab" }
                """).andExpect(status().isBadRequest());

        verify(orderHandler, never()).deliverOrder(any(), any());
    }

    @Test
    void deliverOrder_whenPinDoesNotMatch_returns400WithMessage() throws Exception {
        when(orderHandler.deliverOrder(any(), any())).thenThrow(new InvalidSecurityPinException());

        deliver(VALID_PIN_JSON)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El pin de seguridad no es válido"));
    }

    @Test
    void deliverOrder_whenOrderIsNotReady_returns409() throws Exception {
        when(orderHandler.deliverOrder(any(), any())).thenThrow(new OrderNotReadyException());

        deliver(VALID_PIN_JSON)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Solo se pueden entregar los pedidos en estado listo"));
    }

    @Test
    void deliverOrder_whenOrderIsFromAnotherRestaurant_returns403() throws Exception {
        when(orderHandler.deliverOrder(any(), any())).thenThrow(new OrderNotFromEmployeeRestaurantException());

        deliver(VALID_PIN_JSON).andExpect(status().isForbidden());
    }

    @Test
    void deliverOrder_whenOrderDoesNotExist_returns404() throws Exception {
        when(orderHandler.deliverOrder(any(), any())).thenThrow(new OrderNotFoundException());

        deliver(VALID_PIN_JSON).andExpect(status().isNotFound());
    }

    @Test
    void cancelOrder_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(CANCELLATION_URL, 1L)).andExpect(status().isUnauthorized());
    }

    @Test
    void cancelOrder_withEmployeeRole_returns403() throws Exception {
        asEmployee(patch(CANCELLATION_URL, 1L)).andExpect(status().isForbidden());

        verify(orderHandler, never()).cancelOrder(any());
    }

    @Test
    void cancelOrder_withOwnPendingOrder_returns200WithCancelledOrder() throws Exception {
        when(orderHandler.cancelOrder(1L)).thenReturn(new OrderDetailResponseDto(1L, 7L, 10L, null,
                "CANCELLED", LocalDateTime.of(2026, 12, 18, 12, 0), List.of(new OrderDishResponseDto(3L, 2))));

        cancel().andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelOrder_whenOrderIsNotPending_returns409WithTheRequiredMessage() throws Exception {
        when(orderHandler.cancelOrder(1L)).thenThrow(new OrderCannotBeCancelledException());

        cancel().andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse"));
    }

    @Test
    void cancelOrder_whenOrderBelongsToAnotherCustomer_returns403() throws Exception {
        when(orderHandler.cancelOrder(1L)).thenThrow(new OrderNotFromCustomerException());

        cancel().andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El pedido no pertenece al cliente"));
    }

    @Test
    void cancelOrder_whenOrderDoesNotExist_returns404() throws Exception {
        when(orderHandler.cancelOrder(1L)).thenThrow(new OrderNotFoundException());

        cancel().andExpect(status().isNotFound());
    }

    private ResultActions cancel() throws Exception {
        return mockMvc.perform(patch(CANCELLATION_URL, 1L)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));
    }

    private ResultActions deliver(String body) throws Exception {
        return asEmployee(patch(DELIVERY_URL, 1L).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions asEmployee(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"))));
    }

    private ResultActions asCustomer(String body) throws Exception {
        return mockMvc.perform(post(ORDERS_URL)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
