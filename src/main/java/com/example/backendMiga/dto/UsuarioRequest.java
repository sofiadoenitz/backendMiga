package com.example.backendMiga.dto;

import java.time.LocalDate;

import com.example.backendMiga.model.Rol;
import com.example.backendMiga.validation.RunValido;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.example.backendMiga.validation.Patrones;

public record UsuarioRequest(
            @NotBlank(message = "El RUN es obligatorio")
        @Size(min = 7, max = 9, message = "El RUN debe tener entre 7 y 9 caracteres")
        @RunValido
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        @Pattern(regexp = Patrones.CORREO_PERMITIDO, message = Patrones.MENSAJE_CORREO)
        String correo,

        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres")
        String password,

        @Past(message = "La fecha de nacimiento debe ser en el pasado")
        LocalDate fechaNacimiento,

        @Size(max = 100)
        String region,

        @Size(max = 100)
        String comuna,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección no puede superar 300 caracteres")
        String direccion,

        /** Si no viene, se asigna CLIENTE. */
        Rol rol
) {

}
