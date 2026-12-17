package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.handler.IRestaurantHandler;
import com.pragma.plazoleta.foodcourt.infrastructure.configuration.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.RestaurantSummaryResponseDto;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestaurantRestController.class)
@Import(SecurityConfiguration.class)
class RestaurantRestControllerSecurityTest {

    private static final String RESTAURANTS_URL = "/api/v1/restaurants";
    private static final String VALID_RESTAURANT_JSON = """
            {
              "name": "La Brasa",
              "nit": "900123456",
              "address": "Calle 10 # 20-30",
              "phone": "+573001234567",
              "logoUrl": "https://example.com/logo.png",
              "ownerId": 2
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IRestaurantHandler restaurantHandler;

    @Test
    void createRestaurant_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(RESTAURANTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESTAURANT_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createRestaurant_withOwnerRole_returns403() throws Exception {
        mockMvc.perform(post(RESTAURANTS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESTAURANT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createRestaurant_withAdminRole_returns201WithCreatedRestaurant() throws Exception {
        when(restaurantHandler.createRestaurant(any())).thenReturn(new RestaurantResponseDto(
                5L, "La Brasa", "900123456", "Calle 10 # 20-30", "+573001234567",
                "https://example.com/logo.png", 2L));

        mockMvc.perform(post(RESTAURANTS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESTAURANT_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("La Brasa"))
                .andExpect(jsonPath("$.ownerId").value(2));
    }

    @Test
    void listRestaurants_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(RESTAURANTS_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listRestaurants_withOwnerRole_returns403() throws Exception {
        mockMvc.perform(get(RESTAURANTS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void listRestaurants_withCustomerRole_returns200WithPage() throws Exception {
        when(restaurantHandler.listRestaurants(0, 10)).thenReturn(new PageResponseDto<>(
                List.of(new RestaurantSummaryResponseDto(1L, "Arepas", "https://example.com/a.png")),
                0, 10, 1, 1));

        mockMvc.perform(get(RESTAURANTS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Arepas"))
                .andExpect(jsonPath("$.content[0].logoUrl").value("https://example.com/a.png"))
                .andExpect(jsonPath("$.content[0].nit").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listRestaurants_withNonNumericPage_returns400() throws Exception {
        mockMvc.perform(get(RESTAURANTS_URL).param("page", "abc")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isBadRequest());
        verify(restaurantHandler, never()).listRestaurants(anyInt(), anyInt());
    }
}
