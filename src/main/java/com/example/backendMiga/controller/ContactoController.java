package com.example.backendMiga.controller;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backendMiga.dto.ContactoRequest;
import com.example.backendMiga.dto.ContactoResponse;
import com.example.backendMiga.service.ContactoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/contacto")
@RequiredArgsConstructor
@Tag(name = "Contacto", description = "Envío público de mensajes y gestión desde el panel de administración")
public class ContactoController {
    private final ContactoService contactoService;

    /** Formulario de contacto de la tienda (público). */
    @Operation(summary = "Enviar mensaje de contacto", description = "Endpoint público para enviar dudas o solicitudes desde la tienda")
    @PostMapping
    public ResponseEntity<ContactoResponse> enviar(@Valid @RequestBody ContactoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactoService.enviar(req));
    }

    /** Mensajes recibidos (admin). */
    @Operation(summary = "Listar mensajes recibidos", description = "Requiere rol ADMIN")
    @GetMapping
    public List<ContactoResponse> listar() {
        return contactoService.listar();
    }

    @Operation(summary = "Marcar mensaje como leído", description = "Requiere rol ADMIN")
    @PatchMapping("/{id}/leido")
    public ContactoResponse marcarLeido(@PathVariable Long id) {
        return contactoService.marcarLeido(id);
    }
}
