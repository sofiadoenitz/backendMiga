package com.example.backendMiga.controller;

import com.example.backendMiga.dto.AuthResponse;
import com.example.backendMiga.dto.GoogleLoginRequest;
import com.example.backendMiga.dto.LoginRequest;
import com.example.backendMiga.dto.RefreshTokenRequest;
import com.example.backendMiga.dto.UsuarioRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión, registro, Google Sign-In, perfil y renovación de tokens JWT")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Iniciar sesión", description = "Valida correo y contraseña y devuelve access token JWT, refresh token y datos del usuario")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req.correo(), req.password());
    }

    /** Registro público: siempre queda como CLIENTE. */
    @Operation(summary = "Registrar cliente", description = "Crea una cuenta nueva con rol CLIENTE y devuelve sus tokens JWT")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@Valid @RequestBody UsuarioRequest req) {
        return authService.registrar(req);
    }

    @Operation(summary = "Iniciar sesión con Google", description = "Verifica el ID token de Google y devuelve JWT + usuario")
    @PostMapping("/google")
    public AuthResponse loginGoogle(@Valid @RequestBody GoogleLoginRequest req) {
        return authService.loginGoogle(req.credential());
    }

    @Operation(summary = "Renovar token JWT", description = "Emite un nuevo access token y refresh token a partir de un refresh token válido")
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest req) {
        return authService.refresh(req.refreshToken());
    }

    @Operation(summary = "Obtener perfil autenticado", description = "Devuelve los datos del usuario autenticado por JWT")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me(Principal principal) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(authService.perfil(principal.getName()));
    }

    @Operation(summary = "Actualizar perfil autenticado", description = "Actualiza los datos personales del usuario autenticado conservando su rol")
    @PutMapping("/me")
    public ResponseEntity<UsuarioResponse> actualizarMe(@Valid @RequestBody UsuarioRequest req, Principal principal) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(authService.actualizarPerfil(principal.getName(), req));
    }
}