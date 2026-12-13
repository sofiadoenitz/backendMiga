package com.example.backendMiga.controller;

import java.security.Principal;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
@Tag(name = "Boletas y Pedidos", description = "Checkout de compras, seguimiento de pedidos del cliente y gestión de órdenes en administración")
public class BoletaController {
    private final BoletaService boletaService;

    /**
     * Checkout. Principal = usuario con sesión iniciada (null si compra sin cuenta).
     * Responde 201 con la boleta (vista "compra exitosa") o 409 con el motivo (vista "error en el pago").
     */
    @Operation(summary = "Crear boleta (checkout)", description = "Procesa una compra como usuario autenticado (JWT) o como invitado")
    @PostMapping
    public ResponseEntity<BoletaResponse> comprar(@Valid @RequestBody BoletaRequest req, Principal principal) {
        String correo = (principal != null) ? principal.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.comprar(req, correo));
    }

    /** Compras del cliente con sesión iniciada. */
    @Operation(summary = "Mis compras y seguimiento", description = "Lista las boletas del usuario autenticado ordenadas de la más reciente a la más antigua")
    @GetMapping("/mis-compras")
    public ResponseEntity<List<BoletaResponse>> misCompras(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(boletaService.misCompras(principal.getName()));
    }

    // ---------- Administración (ADMIN y VENDEDOR pueden ver) ----------

    @Operation(summary = "Listar todas las boletas", description = "Requiere rol ADMIN o VENDEDOR")
    @GetMapping
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @Operation(summary = "Obtener boleta por ID", description = "Visible para ADMIN, VENDEDOR o el cliente dueño de la boleta")
    @GetMapping("/{id}")
    public BoletaResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean esStaff = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));
        if (esStaff) {
            return boletaService.obtener(id);
        }
        return boletaService.obtenerParaUsuario(id, auth.getName());
    }

    @Operation(summary = "Actualizar estado del pedido", description = "Cambia el estado de la boleta (PAGADA, EN_PREPARACION, ENTREGADA, RECHAZADA). Requiere rol ADMIN")
    @PutMapping("/{id}/estado")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstadoRequest req) {
        return boletaService.cambiarEstado(id, req.estado());
    }
}
