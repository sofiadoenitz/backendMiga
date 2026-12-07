package com.example.backendMiga.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backendMiga.model.Contacto;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {
    List<Contacto> findAllByOrderByFechaDesc();
}
