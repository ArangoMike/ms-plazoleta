package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.UserAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UsersServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UserRestClientAdapterTest {

    private static final String BASE_URL = "http://users";

    private MockRestServiceServer server;
    private UserRestClientAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new UserRestClientAdapter(builder.build());
    }

    @Test
    void findPhoneByUserId_whenUserExists_returnsPhone() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/7"))
                .andRespond(withSuccess("""
                        {"id": 7, "phone": "+573005698325", "role": "CUSTOMER"}
                        """, MediaType.APPLICATION_JSON));

        assertEquals(Optional.of("+573005698325"), adapter.findPhoneByUserId(7L));
    }

    @Test
    void findPhoneByUserId_whenUserDoesNotExist_returnsEmpty() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/7")).andRespond(withResourceNotFound());

        assertEquals(Optional.empty(), adapter.findPhoneByUserId(7L));
    }

    @Test
    void findPhoneByUserId_whenUsersFails_throwsServiceUnavailable() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/7")).andRespond(withServerError());

        assertThrows(UsersServiceUnavailableException.class, () -> adapter.findPhoneByUserId(7L));
    }

    @Test
    void createEmployeeAccount_whenCreated_returnsNewUserId() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/employees"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("luis@correo.com"))
                .andExpect(jsonPath("$.restaurantId").doesNotExist())
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"id": 50, "firstName": "Luis", "role": "EMPLOYEE"}
                                """));

        Long id = adapter.createEmployeeAccount(employee());

        assertEquals(50L, id);
        server.verify();
    }

    @Test
    void createEmployeeAccount_whenConflict_throwsUserAlreadyExistsWithUsersMessage() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/employees"))
                .andRespond(withStatus(HttpStatus.CONFLICT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"message": "Ya existe un usuario registrado con ese documento de identidad"}
                                """));

        UserAlreadyExistsException ex = assertThrows(UserAlreadyExistsException.class,
                () -> adapter.createEmployeeAccount(employee()));

        assertEquals("Ya existe un usuario registrado con ese documento de identidad", ex.getMessage());
    }

    @Test
    void createEmployeeAccount_whenUsersFails_throwsServiceUnavailable() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/employees"))
                .andRespond(withServerError());

        Employee employee = employee();
        assertThrows(UsersServiceUnavailableException.class, () -> adapter.createEmployeeAccount(employee));
    }

    @Test
    void deleteEmployeeAccount_whenAlreadyDeleted_doesNotFail() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/employees/50"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withResourceNotFound());

        assertDoesNotThrow(() -> adapter.deleteEmployeeAccount(50L));
        server.verify();
    }

    @Test
    void deleteEmployeeAccount_whenDeleted_completes() {
        server.expect(requestTo(BASE_URL + "/api/v1/users/employees/50"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess());

        assertDoesNotThrow(() -> adapter.deleteEmployeeAccount(50L));
        server.verify();
    }

    private Employee employee() {
        return new Employee(null, 10L, "Luis", "Gómez", "1122334455",
                "+573001112233", "luis@correo.com", "secret123");
    }
}