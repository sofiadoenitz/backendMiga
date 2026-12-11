package com.example.backendMiga.controller;

import com.example.backendMiga.dto.GoogleLoginRequest;
import com.example.backendMiga.dto.LoginRequest;
import com.example.backendMiga.dto.UsuarioRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.service.AuthService;
import com.example.backendMiga.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req.correo(), req.password());
    }

    /** Registro público: siempre queda como CLIENTE. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody UsuarioRequest req) {
        return usuarioService.registrar(req);
    }

    @PostMapping("/google")
    public UsuarioResponse loginGoogle(@Valid @RequestBody GoogleLoginRequest req) {
        return authService.loginGoogle(req.credential());
    }
}