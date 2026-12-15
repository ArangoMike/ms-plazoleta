package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.handler.IRestaurantHandler;
import com.pragma.plazoleta.foodcourt.infrastructure.configuration.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    void createRestaurant_withAdminRole_returns201() throws Exception {
        mockMvc.perform(post(RESTAURANTS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESTAURANT_JSON))
                .andExpect(status().isCreated());
    }
}