package com.example.backendMiga.service;

import com.example.backendMiga.dto.AuthResponse;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.UsuarioRepository;
import com.example.backendMiga.security.GoogleTokenVerifier;
import com.example.backendMiga.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private GoogleTokenVerifier googleTokenVerifier;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("test-secret-key-for-miga-pasteleria-2026-min-32-bytes", 3600_000, 604800_000);
        authService = new AuthService(usuarioRepository, usuarioService, googleTokenVerifier, passwordEncoder, jwtService);
    }

    @Test
    void loginExitosoDevuelveJwtYRefreshToken() {
        Usuario u = Usuario.builder()
                .id(1L)
                .run("123456785")
                .nombre("Ana")
                .apellidos("Pérez")
                .correo("admin@duoc.cl")
                .password(passwordEncoder.encode("admin123"))
                .rol(Rol.ADMIN)
                .activo(true)
                .build();
        when(usuarioRepository.findByCorreo("admin@duoc.cl")).thenReturn(Optional.of(u));

        AuthResponse res = authService.login("admin@duoc.cl", "admin123");

        assertNotNull(res.token());
        assertNotNull(res.refreshToken());
        assertEquals("ADMIN", res.usuario().rol().name());
        assertEquals("admin@duoc.cl", jwtService.extraerCorreoSiValido(res.token(), JwtService.TYPE_ACCESS));
    }

    @Test
    void loginFallaConClaveIncorrectaOUsuarioInactivo() {
        Usuario u = Usuario.builder()
                .id(2L)
                .correo("cliente@gmail.com")
                .password(passwordEncoder.encode("secreta"))
                .rol(Rol.CLIENTE)
                .activo(false)
                .build();
        when(usuarioRepository.findByCorreo("cliente@gmail.com")).thenReturn(Optional.of(u));

        assertThrows(ReglaNegocioException.class, () -> authService.login("cliente@gmail.com", "otra"));
        assertThrows(ReglaNegocioException.class, () -> authService.login("cliente@gmail.com", "secreta"));
    }

    @Test
    void refreshRenuevaAccessTokenSiRefreshEsValido() {
        Usuario u = Usuario.builder()
                .id(1L)
                .correo("admin@duoc.cl")
                .nombre("Ana")
                .apellidos("Pérez")
                .rol(Rol.ADMIN)
                .activo(true)
                .build();
        when(usuarioRepository.findByCorreo("admin@duoc.cl")).thenReturn(Optional.of(u));
        String refresh = jwtService.generarRefreshToken(u);

        AuthResponse res = authService.refresh(refresh);

        assertEquals("admin@duoc.cl", jwtService.extraerCorreoSiValido(res.token(), JwtService.TYPE_ACCESS));
        assertThrows(ReglaNegocioException.class, () -> authService.refresh(res.token()));
    }
}
