package com.example.backendMiga.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backendMiga.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
        /** Para el login. */
    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);

}
