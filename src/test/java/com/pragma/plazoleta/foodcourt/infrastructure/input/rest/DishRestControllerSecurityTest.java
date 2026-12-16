package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DishRestController.class)
@Import(SecurityConfiguration.class)
class DishRestControllerSecurityTest {

    private static final String CREATE_DISH_URL = "/api/v1/restaurants/10/dishes";
    private static final String UPDATE_DISH_URL = "/api/v1/dishes/5";
    private static final String CHANGE_DISH_STATUS_URL = "/api/v1/dishes/5/status";
    private static final String VALID_DISH_JSON = """
            {
              "name": "Bandeja paisa",
              "price": 35000,
              "description": "Plato típico antioqueño",
              "imageUrl": "https://example.com/bandeja.png",
              "categoryId": 1
            }
            """;
    private static final String VALID_UPDATE_JSON = """
            { "price": 38000 }
            """;
    private static final String VALID_STATUS_JSON = """
            { "active": false }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IDishHandler dishHandler;

    @Test
    void createDish_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(CREATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_DISH_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createDish_withAdminRole_returns403() throws Exception {
        mockMvc.perform(post(CREATE_DISH_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_DISH_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createDish_withOwnerRole_returns201() throws Exception {
        mockMvc.perform(post(CREATE_DISH_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_DISH_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void updateDish_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(UPDATE_DISH_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateDish_withCustomerRole_returns403() throws Exception {
        mockMvc.perform(patch(UPDATE_DISH_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateDish_withOwnerRole_returns200() throws Exception {
        mockMvc.perform(patch(UPDATE_DISH_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_UPDATE_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void changeDishStatus_withoutToken_returns401() throws Exception {
        mockMvc.perform(patch(CHANGE_DISH_STATUS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_STATUS_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeDishStatus_withEmployeeRole_returns403() throws Exception {
        mockMvc.perform(patch(CHANGE_DISH_STATUS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_STATUS_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeDishStatus_withOwnerRole_returns200() throws Exception {
        mockMvc.perform(patch(CHANGE_DISH_STATUS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_STATUS_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void changeDishStatus_withoutActiveField_returns400() throws Exception {
        mockMvc.perform(patch(CHANGE_DISH_STATUS_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}