package com.example.backendMiga.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.UsuarioRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.service.BoletaService;
import com.example.backendMiga.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión administrativa de usuarios y su historial de compras (solo ADMIN)")
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final BoletaService boletaService;

    @Operation(summary = "Listar usuarios", description = "Requiere rol ADMIN")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Obtener usuario por ID", description = "Requiere rol ADMIN")
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    /** Historial de compras del usuario. */
    @Operation(summary = "Historial de boletas del usuario", description = "Requiere rol ADMIN")
    @GetMapping("/{id}/boletas")
    public List<BoletaResponse> historial(@PathVariable Long id) {
        return boletaService.historialUsuario(id);
    }

    @Operation(summary = "Crear usuario", description = "Permite al ADMIN crear cuentas con rol ADMIN, VENDEDOR o CLIENTE")
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(req));
    }

    @Operation(summary = "Actualizar usuario", description = "Requiere rol ADMIN")
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return usuarioService.actualizar(id, req);
    }

    /** Borrado lógico (desactiva la cuenta). */
    @Operation(summary = "Desactivar usuario", description = "Borrado lógico de usuario. Requiere rol ADMIN")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reactivar usuario", description = "Reactiva un usuario desactivado. Requiere rol ADMIN")
    @PatchMapping("/{id}/reactivar")
    public UsuarioResponse reactivar(@PathVariable Long id) {
        return usuarioService.reactivar(id);
    }
}
