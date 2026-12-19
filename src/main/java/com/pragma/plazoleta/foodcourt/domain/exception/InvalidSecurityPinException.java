package com.pragma.plazoleta.foodcourt.domain.exception;

public class InvalidSecurityPinException extends DomainException {
    public InvalidSecurityPinException() {
        super("El pin de seguridad no es válido");
    }
}
