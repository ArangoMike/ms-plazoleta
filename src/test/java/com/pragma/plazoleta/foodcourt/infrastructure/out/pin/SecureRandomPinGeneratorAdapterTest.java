package com.pragma.plazoleta.foodcourt.infrastructure.out.pin;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SecureRandomPinGeneratorAdapterTest {

    private final SecureRandomPinGeneratorAdapter generator = new SecureRandomPinGeneratorAdapter();

    @Test
    void generate_returnsSixNumericDigits() {
        for (int i = 0; i < 1_000; i++) {
            assertTrue(generator.generate().matches("\\d{6}"));
        }
    }

    @Test
    void generate_producesDifferentPins() {
        Set<String> pins = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            pins.add(generator.generate());
        }
        assertTrue(pins.size() > 90);
    }
}
