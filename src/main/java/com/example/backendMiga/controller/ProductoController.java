package com.example.backendMiga.controller;

import java.util.List;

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
public class ProductoController {
    private final ProductoService productoService;

    // ---------- Tienda ----------

    /** GET /api/v1/productos  o  /api/v1/productos?buscar=chocolate */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String buscar) {
        return productoService.listarTienda(buscar);
    }

    @GetMapping("/ofertas")
    public List<ProductoResponse> ofertas() {
        return productoService.listarOfertas();
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<ProductoResponse> porCategoria(@PathVariable Long categoriaId) {
        return productoService.listarPorCategoria(categoriaId);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    // ---------- Administración ----------

    /** Todos, incluidos los desactivados. */
    @GetMapping("/admin")
    public List<ProductoResponse> listarTodos() {
        return productoService.listarTodos();
    }

    @GetMapping("/stock-critico")
    public List<ProductoResponse> stockCritico() {
        return productoService.listarStockCritico();
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(req));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @PatchMapping("/{id}/reactivar")
    public ProductoResponse reactivar(@PathVariable Long id) {
        return productoService.reactivar(id);
    }

    /** Borrado lógico (lo oculta de la tienda). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
