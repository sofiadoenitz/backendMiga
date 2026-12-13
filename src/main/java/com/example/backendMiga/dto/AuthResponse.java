package com.example.backendMiga.dto;

public record AuthResponse(
        String token,
        String refreshToken,
        UsuarioResponse usuario
) {
}
