package com.example.backendMiga.dto;

import com.example.backendMiga.model.EstadoBoleta;

import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(
            @NotNull(message = "El estado es obligatorio")
        EstadoBoleta estado
) {}
