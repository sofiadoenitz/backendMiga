package com.example.backendMiga.service;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.ItemCompraRequest;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.*;
import com.example.backendMiga.repository.BoletaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import com.example.backendMiga.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @InjectMocks
    private BoletaService boletaService;

    @Test
    void comprarDescuentaStockYCreaBoletaPagada() {
        Categoria tortas = Categoria.builder().id(1L).nombre("Tortas").build();
        Producto torta = Producto.builder()
                .id(1L).codigo("TOR001").nombre("Torta Tres Leches")
                .precio(new BigDecimal("24990")).stock(10).activo(true).personalizable(true).categoria(tortas).build();
        Usuario cliente = Usuario.builder()
                .id(3L).nombre("Carla").apellidos("Muñoz").correo("cliente@gmail.com")
                .region("RM").comuna("Santiago").direccion("Av. 1").rol(Rol.CLIENTE).build();

        when(usuarioRepository.findByCorreo("cliente@gmail.com")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(torta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(50L);
            return b;
        });

        BoletaRequest req = new BoletaRequest(
                null, null, null, null, TipoEntrega.RETIRO_EN_TIENDA,
                LocalDate.now().plusDays(1), null, null, null, null, null,
                List.of(new ItemCompraRequest(1L, 2, null))
        );

        BoletaResponse res = boletaService.comprar(req, "cliente@gmail.com");

        assertEquals(50L, res.id());
        assertEquals(EstadoBoleta.PAGADA, res.estado());
        assertEquals(new BigDecimal("49980"), res.total());
        assertEquals(8, torta.getStock());
    }

    @Test
    void rechazarBoletaDevuelveStockYBloqueaNuevosCambios() {
        Categoria tortas = Categoria.builder().id(1L).nombre("Tortas").build();
        Producto torta = Producto.builder()
                .id(1L).codigo("TOR001").nombre("Torta").precio(new BigDecimal("20000"))
                .stock(4).activo(true).categoria(tortas).build();
        Boleta boleta = Boleta.builder()
                .id(7L).nombreCliente("Carla").apellidosCliente("Muñoz").correoCliente("cliente@gmail.com")
                .tipoEntrega(TipoEntrega.RETIRO_EN_TIENDA).fechaEntrega(LocalDate.now().plusDays(1))
                .estado(EstadoBoleta.PAGADA).total(new BigDecimal("40000")).build();
        boleta.agregarDetalle(DetalleBoleta.builder()
                .producto(torta).cantidad(2).precioUnitario(new BigDecimal("20000")).subtotal(new BigDecimal("40000")).build());

        when(boletaRepository.findById(7L)).thenReturn(Optional.of(boleta));

        BoletaResponse rechazada = boletaService.cambiarEstado(7L, EstadoBoleta.RECHAZADA);

        assertEquals(EstadoBoleta.RECHAZADA, rechazada.estado());
        assertEquals(6, torta.getStock());
        assertThrows(ReglaNegocioException.class, () -> boletaService.cambiarEstado(7L, EstadoBoleta.ENTREGADA));
    }
}
