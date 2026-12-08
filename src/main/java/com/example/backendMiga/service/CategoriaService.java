package com.example.backendMiga.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backendMiga.dto.CategoriaRequest;
import com.example.backendMiga.dto.CategoriaResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Categoria;
import com.example.backendMiga.repository.CategoriaRepository;
import com.example.backendMiga.repository.ProductoRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {
 private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(CategoriaResponse::desde).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return CategoriaResponse.desde(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        if (categoriaRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoría llamada " + req.nombre());
        }
        Categoria categoria = Categoria.builder()
                .nombre(req.nombre().trim())
                .descripcion(req.descripcion())
                .imagen(req.imagen())
                .build();
        return CategoriaResponse.desde(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria categoria = buscar(id);
        boolean cambioNombre = !categoria.getNombre().equalsIgnoreCase(req.nombre());
        if (cambioNombre && categoriaRepository.existsByNombreIgnoreCase(req.nombre())) {
            throw new ReglaNegocioException("Ya existe una categoría llamada " + req.nombre());
        }
        categoria.setNombre(req.nombre().trim());
        categoria.setDescripcion(req.descripcion());
        categoria.setImagen(req.imagen());
        // No hace falta save(): al terminar la transacción JPA guarda los cambios solo.
        return CategoriaResponse.desde(categoria);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
}
