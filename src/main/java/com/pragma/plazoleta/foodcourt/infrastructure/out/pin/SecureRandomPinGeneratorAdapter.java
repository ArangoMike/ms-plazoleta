package com.pragma.plazoleta.foodcourt.infrastructure.out.pin;

import com.pragma.plazoleta.foodcourt.domain.spi.ISecurityPinGeneratorPort;

import java.security.SecureRandom;

public class SecureRandomPinGeneratorAdapter implements ISecurityPinGeneratorPort {

    private static final int PIN_UPPER_BOUND = 1_000_000;
    private static final String PIN_FORMAT = "%06d";

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generate() {
        return PIN_FORMAT.formatted(secureRandom.nextInt(PIN_UPPER_BOUND));
    }
}
