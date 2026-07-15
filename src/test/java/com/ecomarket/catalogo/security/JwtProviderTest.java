package com.ecomarket.catalogo.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider();
        ReflectionTestUtils.setField(jwtProvider, "secret", "EcoMarketSpATestSecretKeyHS256ForAutomatedTestsOnly2026x9876543210");
        jwtProvider.init();
    }

    @Test
    void generarTokenServicio_YValidarlo_Exito() {
        String token = jwtProvider.generarTokenServicio("SISTEMA");
        assertNotNull(token);
        assertTrue(jwtProvider.validarToken(token));
        assertEquals("SISTEMA", jwtProvider.obtenerRol(token));
        assertEquals(0L, jwtProvider.obtenerIdUsuario(token));
    }

    @Test
    void validarToken_Invalido_RetornaFalse() {
        assertFalse(jwtProvider.validarToken("token.invalido.falso"));
    }

    @Test
    void obtenerIdUsuario_CuandoEsStringONull() {
        assertNull(jwtProvider.obtenerIdUsuario("token.falso.invalido"));
    }
}
