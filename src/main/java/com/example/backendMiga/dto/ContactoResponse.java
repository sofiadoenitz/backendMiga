package com.example.backendMiga.dto;

import java.time.LocalDateTime;

import com.example.backendMiga.model.Contacto;

public record ContactoResponse(
        Long id,
        String nombre,
        String correo,
        String comentario,
        LocalDateTime fecha,
        boolean leido
) {
    public static ContactoResponse desde(Contacto c) {
        return new ContactoResponse(c.getId(), c.getNombre(), c.getCorreo(), c.getComentario(), c.getFecha(), c.isLeido());
    }
}
