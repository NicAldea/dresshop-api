package com.dresshop.api.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RunValidatorTest {

    @Test
    void runConDigitoVerificadorCorrecto_esValido() {
        assertTrue(RunValidator.esValido("123456785"));
    }

    @Test
    void runConDigitoK_esValido() {
        assertTrue(RunValidator.esValido("10000013K"));
    }

    @Test
    void runConDigitoIncorrectoOFormatoMalo_esInvalido() {
        assertFalse(RunValidator.esValido("123456789"));
        assertFalse(RunValidator.esValido("12.345.678-5"));
        assertFalse(RunValidator.esValido(null));
    }
}