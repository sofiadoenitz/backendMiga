package com.example.backendMiga.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backendMiga.dto.ProductoRequest;
import com.example.backendMiga.dto.ProductoResponse;
import com.example.backendMiga.service.ProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos (Tortas)", description = "Catálogo público y CRUD administrativo de tortas y productos de pastelería")
public class ProductoController {
    private final ProductoService productoService;

    // ---------- Tienda ----------

    /** GET /api/v1/productos  o  /api/v1/productos?buscar=chocolate */
    @Operation(summary = "Listar productos activos", description = "Devuelve el catálogo visible en la tienda, con filtro opcional por nombre")
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String buscar) {
        return productoService.listarTienda(buscar);
    }

    @Operation(summary = "Listar ofertas", description = "Devuelve los productos activos con oferta vigente")
    @GetMapping("/ofertas")
    public List<ProductoResponse> ofertas() {
        return productoService.listarOfertas();
    }

    @Operation(summary = "Listar por categoría", description = "Filtra productos activos por ID de categoría")
    @GetMapping("/categoria/{categoriaId}")
    public List<ProductoResponse> porCategoria(@PathVariable Long categoriaId) {
        return productoService.listarPorCategoria(categoriaId);
    }

    @Operation(summary = "Obtener producto por ID", description = "Devuelve el detalle de un producto/torta")
    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    // ---------- Administración ----------

    /** Todos, incluidos los desactivados. */
    @Operation(summary = "Listar todos los productos (admin)", description = "Incluye productos desactivados. Requiere rol ADMIN o VENDEDOR")
    @GetMapping("/admin")
    public List<ProductoResponse> listarTodos() {
        return productoService.listarTodos();
    }

    @Operation(summary = "Listar productos con stock crítico", description = "Requiere rol ADMIN o VENDEDOR")
    @GetMapping("/stock-critico")
    public List<ProductoResponse> stockCritico() {
        return productoService.listarStockCritico();
    }

    @Operation(summary = "Crear producto (torta)", description = "Registra un nuevo producto en el catálogo. Requiere rol ADMIN")
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(req));
    }

    @Operation(summary = "Modificar producto (torta)", description = "Actualiza los datos de un producto existente. Requiere rol ADMIN")
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @Operation(summary = "Reactivar producto", description = "Vuelve a habilitar un producto desactivado. Requiere rol ADMIN")
    @PatchMapping("/{id}/reactivar")
    public ProductoResponse reactivar(@PathVariable Long id) {
        return productoService.reactivar(id);
    }

    /** Borrado lógico (lo oculta de la tienda). */
    @Operation(summary = "Eliminar producto (borrado lógico)", description = "Desactiva el producto sin borrar historial de boletas. Requiere rol ADMIN")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
