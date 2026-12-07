package com.example.backendMiga.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backendMiga.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long>{
    boolean existsByNombreIgnoreCase(String nombre);
}
