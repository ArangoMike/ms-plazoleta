package com.pragma.plazoleta.foodcourt.infrastructure.out.security;

import com.pragma.plazoleta.foodcourt.domain.spi.IAuthenticatedUserPort;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.UnauthenticatedUserException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


public class HeaderAuthenticatedUserAdapter implements IAuthenticatedUserPort {

    public static final String USER_ID_HEADER = "X-User-Id";

    @Override
    public Long getCurrentUserId() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            throw new UnauthenticatedUserException();
        }
        String header = attributes.getRequest().getHeader(USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            throw new UnauthenticatedUserException();
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException ex) {
            throw new UnauthenticatedUserException();
        }
    }
}