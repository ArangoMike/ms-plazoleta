package com.pragma.plazoleta.foodcourt.infrastructure.out.client.interceptor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.IOException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class BearerTokenPropagationInterceptorTest {

    private static final byte[] EMPTY_BODY = new byte[0];

    private final BearerTokenPropagationInterceptor interceptor = new BearerTokenPropagationInterceptor();
    private final ClientHttpRequestExecution execution = mock(ClientHttpRequestExecution.class);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void intercept_withAuthenticatedUser_forwardsBearerToken() throws IOException {
        Jwt jwt = Jwt.withTokenValue("user-token").header("alg", "RS256").subject("1").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("/api/v1/users/1"));

        interceptor.intercept(request, EMPTY_BODY, execution);

        assertEquals("Bearer user-token", request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, EMPTY_BODY);
    }

    @Test
    void intercept_withoutAuthentication_sendsRequestWithoutAuthorization() throws IOException {
        MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("/api/v1/users/1"));

        interceptor.intercept(request, EMPTY_BODY, execution);

        assertNull(request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        verify(execution).execute(request, EMPTY_BODY);
    }
}