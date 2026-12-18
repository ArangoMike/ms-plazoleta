package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.exception.UserAlreadyExistsException;
import com.pragma.plazoleta.foodcourt.domain.model.Employee;
import com.pragma.plazoleta.foodcourt.domain.model.Role;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UsersServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.CreateEmployeeClientRequestDto;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.UserClientResponseDto;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.UsersErrorResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@RequiredArgsConstructor
public class UserRestClientAdapter implements IUserClientPort {

    private static final String USER_BY_ID_PATH = "/api/v1/users/{id}";
    private static final String EMPLOYEES_PATH = "/api/v1/users/employees";
    private static final String EMPLOYEE_BY_ID_PATH = "/api/v1/users/employees/{id}";

    private final RestClient usersRestClient;

    @Override
    public Optional<Role> findRoleByUserId(Long userId) {
        try {
            UserClientResponseDto user = usersRestClient.get()
                    .uri(USER_BY_ID_PATH, userId)
                    .retrieve()
                    .body(UserClientResponseDto.class);
            return Optional.ofNullable(user).map(found -> Role.valueOf(found.role()));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new UsersServiceUnavailableException(ex);
        }
    }

    @Override
    public Optional<String> findPhoneByUserId(Long userId) {
        try {
            UserClientResponseDto user = usersRestClient.get()
                    .uri(USER_BY_ID_PATH, userId)
                    .retrieve()
                    .body(UserClientResponseDto.class);
            return Optional.ofNullable(user).map(UserClientResponseDto::phone);
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new UsersServiceUnavailableException(ex);
        }
    }

    @Override
    public Long createEmployeeAccount(Employee employee) {
        CreateEmployeeClientRequestDto request = new CreateEmployeeClientRequestDto(
                employee.getFirstName(), employee.getLastName(), employee.getDocumentNumber(),
                employee.getPhone(), employee.getEmail(), employee.getPassword());
        try {
            UserClientResponseDto created = usersRestClient.post()
                    .uri(EMPLOYEES_PATH)
                    .body(request)
                    .retrieve()
                    .body(UserClientResponseDto.class);
            if (created == null || created.id() == null) {
                throw new IllegalStateException("Users service returned no id for the created employee");
            }
            return created.id();
        } catch (HttpClientErrorException.Conflict ex) {
            throw new UserAlreadyExistsException(messageFrom(ex));
        } catch (HttpClientErrorException ex) {
            throw new IllegalStateException("Users service rejected the employee creation: " + ex.getStatusCode(), ex);
        } catch (RestClientException ex) {
            throw new UsersServiceUnavailableException(ex);
        }
    }

    @Override
    public void deleteEmployeeAccount(Long employeeId) {
        try {
            usersRestClient.delete()
                    .uri(EMPLOYEE_BY_ID_PATH, employeeId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound ignored) {
        } catch (RestClientException ex) {
            throw new UsersServiceUnavailableException(ex);
        }
    }

    private String messageFrom(HttpClientErrorException ex) {
        try {
            UsersErrorResponseDto error = ex.getResponseBodyAs(UsersErrorResponseDto.class);
            return error == null ? null : error.message();
        } catch (RuntimeException parsingError) {
            return null;
        }
    }
}