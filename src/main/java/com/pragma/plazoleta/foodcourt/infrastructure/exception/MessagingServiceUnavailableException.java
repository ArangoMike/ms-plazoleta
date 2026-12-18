package com.pragma.plazoleta.foodcourt.infrastructure.exception;

public class MessagingServiceUnavailableException extends RuntimeException {
    public MessagingServiceUnavailableException(Throwable cause) {
        super("No fue posible notificar al cliente por SMS, intente de nuevo", cause);
    }
}
