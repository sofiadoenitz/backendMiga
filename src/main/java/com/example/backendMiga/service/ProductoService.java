package com.example.backendMiga.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backendMiga.dto.ProductoRequest;
import com.example.backendMiga.dto.ProductoResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Categoria;
import com.example.backendMiga.model.Producto;
import com.example.backendMiga.repository.CategoriaRepository;
import com.example.backendMiga.repository.ProductoRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    // ---------- Consultas para la tienda (solo productos activos) ----------

    public List<ProductoResponse> listarTienda(String buscar) {
        List<Producto> productos = (buscar == null || buscar.isBlank())
                ? productoRepository.findByActivoTrue()
                : productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(buscar.trim());
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    public List<ProductoResponse> listarOfertas() {
        return productoRepository.findByEnOfertaTrueAndActivoTrue().stream().map(ProductoResponse::desde).toList();
    }

    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new RecursoNoEncontradoException("Categoría no encontrada: " + categoriaId);
        }
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId).stream()
                .map(ProductoResponse::desde).toList();
    }

    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(buscar(id));
    }

    // ---------- Consultas para el administrador ----------

    /** Incluye los productos desactivados. */
    public List<ProductoResponse> listarTodos() {
        return productoRepository.findAll().stream().map(ProductoResponse::desde).toList();
    }

    public List<ProductoResponse> listarStockCritico() {
        return productoRepository.findStockCritico().stream().map(ProductoResponse::desde).toList();
    }

    // ---------- Escritura ----------

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        if (productoRepository.existsByCodigo(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + req.codigo());
        }
        Producto producto = new Producto();
        producto.setActivo(true);
        aplicarDatos(producto, req);
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscar(id);
        boolean cambioCodigo = !producto.getCodigo().equals(req.codigo());
        if (cambioCodigo && productoRepository.existsByCodigo(req.codigo())) {
            throw new ReglaNegocioException("Ya existe un producto con el código " + req.codigo());
        }
        aplicarDatos(producto, req);
        return ProductoResponse.desde(producto);
    }

    /**
     * Borrado lógico: el producto se oculta de la tienda pero sigue existiendo,
     * para no romper las boletas antiguas que lo incluyen.
     */
    @Transactional
    public void eliminar(Long id) {
        buscar(id).setActivo(false);
    }

    @Transactional
    public ProductoResponse reactivar(Long id) {
        Producto producto = buscar(id);
        producto.setActivo(true);
        return ProductoResponse.desde(producto);
    }

    // ---------- Apoyo ----------

    private void aplicarDatos(Producto producto, ProductoRequest req) {
        validarOferta(req);
        Categoria categoria = categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + req.categoriaId()));

        producto.setCodigo(req.codigo().trim());
        producto.setNombre(req.nombre().trim());
        producto.setDescripcion(req.descripcion());
        producto.setPrecio(req.precio());
        producto.setPrecioOferta(req.precioOferta());
        producto.setEnOferta(req.enOferta());
        producto.setStock(req.stock());
        producto.setStockCritico(req.stockCritico());
        producto.setPorciones(req.porciones());
        producto.setPersonalizable(req.personalizable());
        producto.setAlergenos(req.alergenos());
        producto.setImagen(req.imagen());
        producto.setCategoria(categoria);
    }

    /** Regla: si está en oferta debe tener precio de oferta, y debe ser menor al precio normal. */
    private void validarOferta(ProductoRequest req) {
        if (!req.enOferta()) {
            return;
        }
        if (req.precioOferta() == null) {
            throw new ReglaNegocioException("Un producto en oferta debe tener precio de oferta");
        }
        if (req.precioOferta().compareTo(req.precio()) >= 0) {
            throw new ReglaNegocioException("El precio de oferta debe ser menor al precio normal");
        }
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }
}
