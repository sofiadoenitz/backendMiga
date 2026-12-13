package com.example.backendMiga.service;

import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private Usuario admin;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService("test-secret-key-for-miga-pasteleria-2026-min-32-bytes", 3600_000, 604800_000);
        admin = Usuario.builder()
                .id(1L)
                .correo("admin@duoc.cl")
                .nombre("Ana")
                .apellidos("Pérez")
                .rol(Rol.ADMIN)
                .activo(true)
                .build();
    }

    @Test
    void generaYValidaAccessYRefreshToken() {
        String access = jwtService.generarAccessToken(admin);
        String refresh = jwtService.generarRefreshToken(admin);

        assertEquals("admin@duoc.cl", jwtService.extraerCorreoSiValido(access, JwtService.TYPE_ACCESS));
        assertNull(jwtService.extraerCorreoSiValido(access, JwtService.TYPE_REFRESH));

        assertEquals("admin@duoc.cl", jwtService.extraerCorreoSiValido(refresh, JwtService.TYPE_REFRESH));
        assertNull(jwtService.extraerCorreoSiValido(refresh, JwtService.TYPE_ACCESS));
    }

    @Test
    void rechazaTokenAlteradoOInvalido() {
        String access = jwtService.generarAccessToken(admin);
        String alterado = access.substring(0, access.length() - 4) + "XXXX";

        assertNull(jwtService.extraerCorreoSiValido(alterado, JwtService.TYPE_ACCESS));
        assertNull(jwtService.extraerCorreoSiValido("no-es-jwt", JwtService.TYPE_ACCESS));
        assertNull(jwtService.extraerCorreoSiValido("", JwtService.TYPE_ACCESS));
    }
}
