package com.pragma.plazoleta.foodcourt.infrastructure.out.security;

import com.pragma.plazoleta.foodcourt.infrastructure.exception.UnauthenticatedUserException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtAuthenticatedUserAdapterTest {

    private final JwtAuthenticatedUserAdapter adapter = new JwtAuthenticatedUserAdapter();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserId_withJwtAuthentication_returnsSubjectAsLong() {
        authenticateWithSubject("7");

        assertEquals(7L, adapter.getCurrentUserId());
    }

    @Test
    void getCurrentUserId_withoutAuthentication_throwsUnauthenticated() {
        assertThrows(UnauthenticatedUserException.class, adapter::getCurrentUserId);
    }

    @Test
    void getCurrentUserId_withNonJwtAuthentication_throwsUnauthenticated() {
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken("user", "password"));

        assertThrows(UnauthenticatedUserException.class, adapter::getCurrentUserId);
    }

    @Test
    void getCurrentUserId_withNonNumericSubject_throwsUnauthenticated() {
        authenticateWithSubject("not-a-number");

        assertThrows(UnauthenticatedUserException.class, adapter::getCurrentUserId);
    }

    private void authenticateWithSubject(String subject) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(subject)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}