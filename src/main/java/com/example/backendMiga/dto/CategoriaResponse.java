package com.example.backendMiga.dto;

import com.example.backendMiga.model.Categoria;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        String imagen
) {
        public static CategoriaResponse desde(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), c.getImagen());
    }
}
