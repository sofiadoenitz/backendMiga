package com.example.backendMiga.dto;

import java.time.LocalDate;

import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;

public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        String region,
        String comuna,
        String direccion,
        Rol rol,
        boolean activo
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getRun(),
                u.getNombre(),
                u.getApellidos(),
                u.getCorreo(),
                u.getFechaNacimiento(),
                u.getRegion(),
                u.getComuna(),
                u.getDireccion(),
                u.getRol(),
                u.isActivo()
        );
    }
}
