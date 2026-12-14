package com.example.backendMiga.service;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.ItemCompraRequest;
import com.example.backendMiga.dto.PagoOnepayResponse;
import com.example.backendMiga.model.*;
import com.example.backendMiga.repository.BoletaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import com.example.backendMiga.repository.UsuarioRepository;
import com.example.backendMiga.transbank.WebpayClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnepayServiceTest {

    @Mock private BoletaRepository boletaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private WebpayClient webpay;

    private OnepayService onepayService;
    private Producto torta;

    @BeforeEach
    void setUp() {
        BoletaService boletaService = new BoletaService(boletaRepository, productoRepository, usuarioRepository);
        onepayService = new OnepayService(boletaService, boletaRepository, webpay, "http://localhost:8080/");
        torta = Producto.builder()
                .id(1L).codigo("TOR001").nombre("Torta Tres Leches")
                .precio(new BigDecimal("24990")).stock(10).activo(true).personalizable(true).build();
    }

    private BoletaRequest pedido() {
        return new BoletaRequest(
                null, "Carla", "Muñoz", "cliente@gmail.com", TipoEntrega.RETIRO_EN_TIENDA,
                LocalDate.now().plusDays(1), null, null, null, null, null,
                List.of(new ItemCompraRequest(1L, 2, null)));
    }

    private Boleta pendiente() {
        Boleta b = Boleta.builder().id(7L).estado(EstadoBoleta.PENDIENTE_PAGO).metodoPago(MetodoPago.ONEPAY)
                .pagoToken("tok").total(new BigDecimal("49980")).build();
        b.agregarDetalle(DetalleBoleta.builder().producto(torta).cantidad(2).build());
        torta.setStock(8); // ya reservado
        return b;
    }

    @Test
    void iniciarCreaBoletaPendienteYTransaccionPorElTotal() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(torta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(7L);
            return b;
        });
        when(webpay.crear(eq("MIGA-7"), anyString(), eq(49980L), eq("http://localhost:8080/api/v1/pagos/onepay/retorno")))
                .thenReturn(new WebpayClient.Transaccion("tok", "https://webpay/init"));

        PagoOnepayResponse r = onepayService.iniciar(pedido(), null);

        assertEquals(7L, r.boletaId());
        assertEquals("tok", r.token());
        assertEquals("https://webpay/init", r.url());
        assertEquals(8, torta.getStock());
    }

    @Test
    void confirmarAprobadoDejaLaBoletaPagada() {
        Boleta b = pendiente();
        when(boletaRepository.findByPagoToken("tok")).thenReturn(Optional.of(b));
        when(webpay.confirmar("tok")).thenReturn(new WebpayClient.Resultado(0, "AUTHORIZED", "1213", 49980L, "VD"));

        onepayService.confirmar("tok");

        assertEquals(EstadoBoleta.PAGADA, b.getEstado());
        assertEquals("1213", b.getCodigoAutorizacion());
        assertEquals(8, torta.getStock());
    }

    @Test
    void confirmarRechazadoDevuelveElStock() {
        Boleta b = pendiente();
        when(boletaRepository.findByPagoToken("tok")).thenReturn(Optional.of(b));
        when(webpay.confirmar("tok")).thenReturn(new WebpayClient.Resultado(-1, "FAILED", null, 49980L, "VD"));

        onepayService.confirmar("tok");

        assertEquals(EstadoBoleta.RECHAZADA, b.getEstado());
        assertNotNull(b.getMotivoRechazo());
        assertEquals(10, torta.getStock());
    }

    @Test
    void confirmarDosVecesNoVuelveALlamarATransbank() {
        Boleta b = pendiente();
        b.setEstado(EstadoBoleta.PAGADA);
        when(boletaRepository.findByPagoToken("tok")).thenReturn(Optional.of(b));

        onepayService.confirmar("tok");

        verify(webpay, never()).confirmar(anyString());
    }

    @Test
    void cancelarEnElFormularioRechazaYDevuelveStock() {
        Boleta b = pendiente();
        when(boletaRepository.findByPagoToken("tok")).thenReturn(Optional.of(b));

        onepayService.anularPorToken("tok", "Cancelaste el pago en Onepay.");

        assertEquals(EstadoBoleta.RECHAZADA, b.getEstado());
        assertEquals(10, torta.getStock());
    }
}
