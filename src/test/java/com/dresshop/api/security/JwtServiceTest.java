package com.dresshop.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String CLAVE = "ZHJlc3Nob3AtY2xhdmUtc2VjcmV0YS1zb2xvLXBhcmEtcHJ1ZWJhcy11bml0YXJpYXM=";
    private static final String OTRA_CLAVE = "b3RyYS1jbGF2ZS1zZWNyZXRhLWRpc3RpbnRhLXBhcmEtcHJvYmFyLWZpcm1hcy1qd3Q=";

    private final JwtService jwtService = new JwtService(CLAVE, 3_600_000);

    @Test
    void tokenGenerado_seValidaYContieneCorreoYRol() {
        String token = jwtService.generateToken("comprador@gmail.com", "CLIENTE");

        Claims claims = jwtService.validateToken(token);

        assertEquals("comprador@gmail.com", claims.getSubject());
        assertEquals("CLIENTE", claims.get("role", String.class));
    }

    @Test
    void tokenFirmadoConOtraClave_esRechazado() {
        JwtService falsificador = new JwtService(OTRA_CLAVE, 3_600_000);
        String tokenFalso = falsificador.generateToken("hacker@gmail.com", "ADMIN");

        assertThrows(JwtException.class, () -> jwtService.validateToken(tokenFalso));
    }

    @Test
    void tokenVencido_esRechazado() {
        JwtService expirado = new JwtService(CLAVE, -1_000);
        String tokenVencido = expirado.generateToken("comprador@gmail.com", "CLIENTE");

        assertThrows(JwtException.class, () -> jwtService.validateToken(tokenVencido));
    }
}