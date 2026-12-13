package com.example.backendMiga.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.backendMiga.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long>{
    /** Productos visibles en la tienda. */
    List<Producto> findByActivoTrue();

    /** Vista Categorías. */
    List<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId);

    /** Vista Ofertas. */
    List<Producto> findByEnOfertaTrueAndActivoTrue();

    boolean existsByCodigo(String codigo);

    /** Para no borrar una categoría que todavía tiene productos. */
    boolean existsByCategoriaId(Long categoriaId);

    /** Buscador de la tienda: busca por nombre sin importar mayúsculas. */
    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String texto);

    /** Vista "stock crítico" del admin. */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stockCritico IS NOT NULL AND p.stock <= p.stockCritico")
    List<Producto> findStockCritico();
}
