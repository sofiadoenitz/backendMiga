package com.example.backendMiga.controller;
import java.util.List;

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
public class ContactoController {
    private final ContactoService contactoService;

    /** Formulario de contacto de la tienda (público). */
    @PostMapping
    public ResponseEntity<ContactoResponse> enviar(@Valid @RequestBody ContactoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactoService.enviar(req));
    }

    /** Mensajes recibidos (admin). */
    @GetMapping
    public List<ContactoResponse> listar() {
        return contactoService.listar();
    }
}
