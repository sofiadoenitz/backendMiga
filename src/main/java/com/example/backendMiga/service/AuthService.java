package com.example.backendMiga.service;

import com.example.backendMiga.dto.UsuarioResponse;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.UsuarioRepository;
import com.example.backendMiga.security.GoogleTokenVerifier;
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
    private final GoogleTokenVerifier googleTokenVerifier;
    private final PasswordEncoder passwordEncoder;

    /** Verifica el token de Google, busca al usuario por correo y, si no existe, lo crea como CLIENTE. */
    @Transactional
    public UsuarioResponse loginGoogle(String credential) {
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
        return UsuarioResponse.desde(u);
    }
        /** Login con correo y contraseña. El mensaje es el mismo si falla el correo o la contraseña. */
        public UsuarioResponse login(String correo, String password) {
            Usuario u = usuarioRepository.findByCorreo(correo.trim().toLowerCase())
                    .orElseThrow(() -> new ReglaNegocioException("Correo o contraseña incorrectos"));
            if (!passwordEncoder.matches(password, u.getPassword()))
                throw new ReglaNegocioException("Correo o contraseña incorrectos");
            if (!u.isActivo()) throw new ReglaNegocioException("Tu cuenta está desactivada");
            return UsuarioResponse.desde(u);
        }
        
    private static String texto(Object valor, String porDefecto) {
        return valor instanceof String s && !s.isBlank() ? s.trim() : porDefecto;
    }

    private static String recortar(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}