package com.example.backendMiga.service;

import com.example.backendMiga.dto.AuthResponse;
import com.example.backendMiga.dto.UsuarioRequest;
import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.UsuarioRepository;
import com.example.backendMiga.security.GoogleTokenVerifier;
import com.example.backendMiga.security.JwtService;
import com.example.backendMiga.validation.Patrones;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Verifica el token de Google, busca al usuario por correo y, si no existe, lo crea como CLIENTE. */
    @Transactional
    public AuthResponse loginGoogle(String credential) {
        GoogleIdToken.Payload p = googleTokenVerifier.verificar(credential);
        String correo = p.getEmail().trim().toLowerCase();
        if (!correo.matches(Patrones.CORREO_PERMITIDO))
            throw new ReglaNegocioException(Patrones.MENSAJE_CORREO);

        Usuario u = usuarioRepository.findByCorreo(correo).orElseGet(() -> {
            String nombre = texto(p.get("given_name"), texto(p.get("name"), correo.substring(0, correo.indexOf('@'))));
            String apellidos = texto(p.get("family_name"), "");
            return usuarioRepository.save(Usuario.builder()
                    .correo(correo)
                    .nombre(recortar(nombre, 50))
                    .apellidos(recortar(apellidos, 100))
                    .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                    .rol(Rol.CLIENTE)
                    .build());
        });

        if (!u.isActivo()) throw new ReglaNegocioException("Tu cuenta está desactivada");
        return construirRespuesta(u);
    }

    /** Login con correo y contraseña. El mensaje es el mismo si falla el correo o la contraseña. */
    public AuthResponse login(String correo, String password) {
        Usuario u = usuarioRepository.findByCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new ReglaNegocioException("Correo o contraseña incorrectos"));
        if (!passwordEncoder.matches(password, u.getPassword()))
            throw new ReglaNegocioException("Correo o contraseña incorrectos");
        if (!u.isActivo()) throw new ReglaNegocioException("Tu cuenta está desactivada");
        return construirRespuesta(u);
    }

    @Transactional
    public AuthResponse registrar(UsuarioRequest req) {
        UsuarioResponse creado = usuarioService.registrar(req);
        Usuario u = usuarioRepository.findByCorreo(creado.correo())
                .orElseThrow(() -> new ReglaNegocioException("No se pudo iniciar sesión tras el registro"));
        return construirRespuesta(u);
    }

    public AuthResponse refresh(String refreshToken) {
        String correo = jwtService.extraerCorreoSiValido(refreshToken, JwtService.TYPE_REFRESH);
        if (correo == null) {
            throw new ReglaNegocioException("El refresh token es inválido o expiró");
        }
        Usuario u = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado"));
        if (!u.isActivo()) {
            throw new ReglaNegocioException("Tu cuenta está desactivada");
        }
        return construirRespuesta(u);
    }

    public UsuarioResponse perfil(String correo) {
        return usuarioService.obtenerPorCorreo(correo);
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(String correo, UsuarioRequest req) {
        UsuarioResponse actual = usuarioService.obtenerPorCorreo(correo);
        UsuarioRequest seguro = new UsuarioRequest(
                req.run(),
                req.nombre(),
                req.apellidos(),
                req.correo(),
                req.password(),
                req.fechaNacimiento(),
                req.region(),
                req.comuna(),
                req.direccion(),
                actual.rol()
        );
        return usuarioService.actualizar(actual.id(), seguro);
    }

    private AuthResponse construirRespuesta(Usuario u) {
        return new AuthResponse(
                jwtService.generarAccessToken(u),
                jwtService.generarRefreshToken(u),
                UsuarioResponse.desde(u)
        );
    }
        
    private static String texto(Object valor, String porDefecto) {
        return valor instanceof String s && !s.isBlank() ? s.trim() : porDefecto;
    }

    private static String recortar(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}