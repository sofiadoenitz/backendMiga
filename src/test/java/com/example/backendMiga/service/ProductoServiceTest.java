package com.example.backendMiga.service;

import com.example.backendMiga.dto.ProductoRequest;
import com.example.backendMiga.dto.ProductoResponse;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Categoria;
import com.example.backendMiga.model.Producto;
import com.example.backendMiga.repository.CategoriaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @InjectMocks
    private ProductoService productoService;

    @Test
    void crearTortaValidaGuardaYDevuelveProducto() {
        Categoria tortas = Categoria.builder().id(1L).nombre("Tortas").build();
        ProductoRequest req = new ProductoRequest(
                "TOR010", "Torta Lúcuma", "Con manjar casero", new BigDecimal("25990"),
                null, false, 8, 2, 15, true, "Gluten, lácteos", "/img/tarta-fresas.jpg", 1L);

        when(productoRepository.existsByCodigo("TOR010")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(tortas));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProductoResponse res = productoService.crear(req);

        assertEquals(10L, res.id());
        assertEquals("Torta Lúcuma", res.nombre());
        assertEquals("Tortas", res.categoriaNombre());
        assertTrue(res.activo());
    }

    @Test
    void rechazaOfertaConPrecioMayorOIgualAlNormal() {
        ProductoRequest req = new ProductoRequest(
                "TOR011", "Torta Selva", "Chocolate", new BigDecimal("20000"),
                new BigDecimal("22000"), true, 5, 2, 12, true, null, null, 1L);

        when(productoRepository.existsByCodigo("TOR011")).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> productoService.crear(req));
    }

    @Test
    void eliminarRealizaBorradoLogico() {
        Categoria tortas = Categoria.builder().id(1L).nombre("Tortas").build();
        Producto p = Producto.builder()
                .id(5L).codigo("TOR005").nombre("Torta").precio(new BigDecimal("20000"))
                .stock(5).activo(true).categoria(tortas).build();
        when(productoRepository.findById(5L)).thenReturn(Optional.of(p));

        productoService.eliminar(5L);

        assertFalse(p.isActivo());
    }
}
