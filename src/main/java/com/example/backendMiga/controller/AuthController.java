package com.example.backendMiga.controller;

import com.example.backendMiga.dto.GoogleLoginRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/google")
    public UsuarioResponse loginGoogle(@Valid @RequestBody GoogleLoginRequest req) {
        return authService.loginGoogle(req.credential());
    }
}