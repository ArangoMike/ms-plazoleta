package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.dto.response.CategorySummaryResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.MenuDishResponseDto;
import com.pragma.plazoleta.foodcourt.application.dto.response.PageResponseDto;
import com.pragma.plazoleta.foodcourt.application.handler.IDishHandler;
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

@WebMvcTest(DishRestController.class)
@Import(SecurityConfiguration.class)
class DishRestControllerSecurityTest {

    private static final String CREATE_DISH_URL = "/api/v1/restaurants/10/dishes";
    private static final String LIST_DISHES_URL = "/api/v1/restaurants/10/dishes";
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

    @Test
    void listRestaurantDishes_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(LIST_DISHES_URL))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listRestaurantDishes_withOwnerRole_returns403() throws Exception {
        mockMvc.perform(get(LIST_DISHES_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void listRestaurantDishes_withCustomerRole_returns200WithPage() throws Exception {
        when(dishHandler.listRestaurantDishes(10L, 3L, 0, 10)).thenReturn(new PageResponseDto<>(
                List.of(new MenuDishResponseDto(1L, "Bandeja paisa", "Plato típico", 35000,
                        "https://example.com/bandeja.png", new CategorySummaryResponseDto(3L, "Típicos"))),
                0, 10, 1, 1));

        mockMvc.perform(get(LIST_DISHES_URL).param("categoryId", "3")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Bandeja paisa"))
                .andExpect(jsonPath("$.content[0].price").value(35000))
                .andExpect(jsonPath("$.content[0].category.id").value(3))
                .andExpect(jsonPath("$.content[0].category.name").value("Típicos"))
                .andExpect(jsonPath("$.content[0].active").doesNotExist())
                .andExpect(jsonPath("$.content[0].restaurantId").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listRestaurantDishes_withNonNumericCategoryId_returns400() throws Exception {
        mockMvc.perform(get(LIST_DISHES_URL).param("categoryId", "abc")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isBadRequest());
        verify(dishHandler, never()).listRestaurantDishes(any(), any(), anyInt(), anyInt());
    }

    @Test
    void listRestaurantDishes_whenRestaurantDoesNotExist_returns404() throws Exception {
        when(dishHandler.listRestaurantDishes(10L, null, 0, 10)).thenThrow(new RestaurantNotFoundException());

        mockMvc.perform(get(LIST_DISHES_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isNotFound());
    }
}