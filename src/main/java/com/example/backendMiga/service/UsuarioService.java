package com.example.backendMiga.service;

import java.util.List;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.backendMiga.dto.UsuarioRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {
private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse obtenerPorCorreo(String correo) {
        return UsuarioResponse.desde(usuarioRepository.findByCorreo(correo.toLowerCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado")));
    }

    /** Creación desde el panel de administración: el admin elige el rol. */
    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        Rol rol = req.rol() != null ? req.rol() : Rol.CLIENTE;
        return UsuarioResponse.desde(crearConRol(req, rol));
    }

    /** Registro público desde la tienda: siempre queda como CLIENTE, aunque envíen otro rol. */
    @Transactional
    public UsuarioResponse registrar(UsuarioRequest req) {
        return UsuarioResponse.desde(crearConRol(req, Rol.CLIENTE));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscar(id);
        String run = normalizarRun(req.run());
        String correo = req.correo().trim().toLowerCase();

        if (!Objects.equals(usuario.getRun(), run) && usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Ya existe un usuario con el RUN " + run);
        }
        if (!Objects.equals(usuario.getCorreo(), correo) && usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("El correo " + correo + " ya está registrado");
        }

        usuario.setRun(run);
        usuario.setCorreo(correo);
        copiarDatosPersonales(usuario, req);
        // Si no envían contraseña, se mantiene la actual.
        if (req.password() != null && !req.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(req.password()));
        }
        if (req.rol() != null) {
            usuario.setRol(req.rol());
        }
        return UsuarioResponse.desde(usuario);
    }

    /** Borrado lógico: el usuario no puede volver a entrar, pero sus boletas se conservan. */
    @Transactional
    public void eliminar(Long id) {
        buscar(id).setActivo(false);
    }

    @Transactional
    public UsuarioResponse reactivar(Long id) {
        Usuario u = buscar(id);
        u.setActivo(true);
        return UsuarioResponse.desde(u);
    }

    // ---------- Apoyo ----------

    private Usuario crearConRol(UsuarioRequest req, Rol rol) {
        String run = normalizarRun(req.run());
        String correo = req.correo().trim().toLowerCase();

        if (usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Ya existe un usuario con el RUN " + run);
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("El correo " + correo + " ya está registrado");
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria");
        }

        Usuario usuario = new Usuario();
        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(req.password())); // nunca en texto plano
        usuario.setRol(rol);
        usuario.setActivo(true);
        copiarDatosPersonales(usuario, req);
        return usuarioRepository.save(usuario);
    }

    private void copiarDatosPersonales(Usuario usuario, UsuarioRequest req) {
        usuario.setNombre(req.nombre().trim());
        usuario.setApellidos(req.apellidos().trim());
        usuario.setFechaNacimiento(req.fechaNacimiento());
        usuario.setRegion(req.region());
        usuario.setComuna(req.comuna());
        usuario.setDireccion(req.direccion());
    }

    private String normalizarRun(String run) {
        return run.trim().toUpperCase();
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }
}
