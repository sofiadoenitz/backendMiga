package com.example.backendMiga.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backendMiga.model.Boleta;

public interface BoletaRepository extends JpaRepository<Boleta, Long>{
  /** Listado de órdenes del admin, de la más reciente a la más antigua. */
    List<Boleta> findAllByOrderByFechaDesc();

    /** "Mis compras" del cliente e historial del usuario en el admin. */
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}
