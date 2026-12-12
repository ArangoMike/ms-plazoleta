package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.model.Role;
import com.pragma.plazoleta.foodcourt.domain.spi.IUserClientPort;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UsersServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.UserClientResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@RequiredArgsConstructor
public class UserRestClientAdapter implements IUserClientPort {

    private static final String USER_BY_ID_PATH = "/api/v1/users/{id}";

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
}