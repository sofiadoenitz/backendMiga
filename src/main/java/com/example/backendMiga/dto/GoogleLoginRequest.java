package com.example.backendMiga.dto;

import jakarta.validation.constraints.NotBlank;

/** "credential" es el ID token (JWT) que Google entrega al frontend. */
public record GoogleLoginRequest(@NotBlank(message = "Falta el token de Google") String credential) {}