package com.example.backendMiga.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.example.backendMiga.validation.Patrones;

public record ContactoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        @Pattern(regexp = Patrones.CORREO_PERMITIDO, message = Patrones.MENSAJE_CORREO)
        String correo,

        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 500, message = "El comentario no puede superar 500 caracteres")
        String comentario
) {

}
