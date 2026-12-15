package com.pragma.plazoleta.foodcourt.infrastructure.input.rest;

import com.pragma.plazoleta.foodcourt.application.handler.IEmployeeHandler;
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

@WebMvcTest(EmployeeRestController.class)
@Import(SecurityConfiguration.class)
class EmployeeRestControllerSecurityTest {

    private static final String CREATE_EMPLOYEE_URL = "/api/v1/restaurants/10/employees";
    private static final String VALID_EMPLOYEE_JSON = """
            {
              "firstName": "Luis",
              "lastName": "Gómez",
              "documentNumber": "1122334455",
              "phone": "+573001112233",
              "email": "luis@correo.com",
              "password": "secret123"
            }
            """;
    private static final String INVALID_PHONE_JSON = """
            {
              "firstName": "Luis",
              "lastName": "Gómez",
              "documentNumber": "1122334455",
              "phone": "+57300111223344",
              "email": "luis@correo.com",
              "password": "secret123"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEmployeeHandler employeeHandler;

    @Test
    void createEmployee_withoutToken_returns401() throws Exception {
        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createEmployee_withAdminRole_returns403() throws Exception {
        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createEmployee_withOwnerRole_returns201() throws Exception {
        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void createEmployee_withInvalidPhone_returns400() throws Exception {
        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_PHONE_JSON))
                .andExpect(status().isBadRequest());
    }
}