package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.request.OrderRequestDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.OrderResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IOrderHandler;
import com.pragma.plazoleta.foodcourt.domain.exception.CustomerHasOrderInProgressException;
import com.pragma.plazoleta.foodcourt.domain.exception.InvalidOrderDishesException;
import com.pragma.plazoleta.foodcourt.domain.exception.RestaurantNotFoundException;
import com.pragma.plazoleta.foodcourt.infrastructure.configuration.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderRestController.class)
@Import(SecurityConfiguration.class)
class OrderRestControllerSecurityTest {

    private static final String ORDERS_URL = "/api/v1/orders";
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

    private ResultActions asCustomer(String body) throws Exception {
        return mockMvc.perform(post(ORDERS_URL)
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
