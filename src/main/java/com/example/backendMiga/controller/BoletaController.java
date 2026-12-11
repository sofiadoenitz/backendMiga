package com.example.backendMiga.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.CambioEstadoRequest;
import com.example.backendMiga.service.BoletaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
public class BoletaController {
    private final BoletaService boletaService;

    /**
     * Checkout. Principal = usuario con sesión iniciada (null si compra sin cuenta).
     * Responde 201 con la boleta (vista "compra exitosa") o 409 con el motivo (vista "error en el pago").
     */
    @PostMapping
    public ResponseEntity<BoletaResponse> comprar(@Valid @RequestBody BoletaRequest req, Principal principal) {
        String correo = (principal != null) ? principal.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.comprar(req, correo));
    }

    /** Compras del cliente con sesión iniciada. */
    @GetMapping("/mis-compras")
    public ResponseEntity<List<BoletaResponse>> misCompras(
            Principal principal,
            @RequestParam(required = false) Long usuarioId) {
        if (principal != null) {
            return ResponseEntity.ok(boletaService.misCompras(principal.getName()));
        }
        if (usuarioId != null) {
            return ResponseEntity.ok(boletaService.historialUsuario(usuarioId));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    // ---------- Administración (ADMIN y VENDEDOR pueden ver) ----------

    @GetMapping
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @PutMapping("/{id}/estado")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest req) {
        return boletaService.cambiarEstado(id, req.estado());
    }
}
