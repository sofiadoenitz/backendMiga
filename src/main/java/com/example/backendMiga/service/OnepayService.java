package com.example.backendMiga.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.PagoOnepayResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.model.EstadoBoleta;
import com.example.backendMiga.model.MetodoPago;
import com.example.backendMiga.repository.BoletaRepository;
import com.example.backendMiga.transbank.WebpayClient;

import lombok.extern.slf4j.Slf4j;

/**
 * Pago con Onepay (a través de Webpay Plus).
 *
 * Flujo:
 * 1. iniciar(): crea la boleta en PENDIENTE_PAGO (reservando stock) y la transacción en Transbank.
 * 2. El frontend envía al cliente al formulario de Transbank, donde elige Onepay y paga desde la app.
 * 3. Transbank vuelve a /api/v1/pagos/onepay/retorno → confirmar() o anular().
 * 4. El backend redirige al frontend, que consulta el resultado con obtenerPorToken().
 */
@Slf4j
@Service
public class OnepayService {

    /** Tiempo máximo que una boleta puede quedar esperando el pago antes de liberar el stock. */
    static final int MINUTOS_EXPIRACION = 20;
    static final String PREFIJO_ORDEN = "MIGA-";

    private final BoletaService boletaService;
    private final BoletaRepository boletaRepository;
    private final WebpayClient webpay;
    private final String urlRetorno;

    public OnepayService(BoletaService boletaService, BoletaRepository boletaRepository, WebpayClient webpay,
                         @Value("${app.backend-url:http://localhost:8080}") String backendUrl) {
        this.boletaService = boletaService;
        this.boletaRepository = boletaRepository;
        this.webpay = webpay;
        this.urlRetorno = quitarSlashFinal(backendUrl) + "/api/v1/pagos/onepay/retorno";
    }

    /** Paso 1. Si Transbank falla, la transacción hace rollback y el stock no se toca. */
    @Transactional
    public PagoOnepayResponse iniciar(BoletaRequest req, String correoUsuario) {
        Boleta boleta = boletaService.construirBoleta(req, correoUsuario, EstadoBoleta.PENDIENTE_PAGO, MetodoPago.ONEPAY);
        long monto = boleta.getTotal().setScale(0, RoundingMode.HALF_UP).longValueExact();
        if (monto <= 0) {
            throw new ReglaNegocioException("El total del pedido debe ser mayor a cero");
        }
        boleta = boletaRepository.save(boleta);

        String ordenCompra = PREFIJO_ORDEN + boleta.getId();
        String sesionId = UUID.randomUUID().toString();
        WebpayClient.Transaccion tx = webpay.crear(ordenCompra, sesionId, monto, urlRetorno);

        boleta.setPagoToken(tx.token());
        return new PagoOnepayResponse(boleta.getId(), tx.token(), tx.url());
    }

    /** Paso 3 (camino normal): el cliente terminó en el formulario de Transbank. */
    @Transactional
    public Boleta confirmar(String token) {
        Boleta boleta = buscarPorToken(token);
        if (boleta.getEstado() != EstadoBoleta.PENDIENTE_PAGO) {
            return boleta; // ya procesada (p. ej. el cliente recargó la página): no se confirma dos veces
        }
        WebpayClient.Resultado r;
        try {
            r = webpay.confirmar(token);
        } catch (ReglaNegocioException e) {
            log.warn("Commit Onepay/Webpay falló para boleta {}: {}", boleta.getId(), e.getMessage());
            rechazar(boleta, "Transbank no pudo confirmar el pago.");
            return boleta;
        }
        long esperado = boleta.getTotal().setScale(0, RoundingMode.HALF_UP).longValueExact();
        if (r.aprobada() && r.monto() == esperado) {
            boleta.setEstado(EstadoBoleta.PAGADA);
            boleta.setCodigoAutorizacion(r.codigoAutorizacion());
            boleta.setMotivoRechazo(null);
        } else if (r.aprobada()) {
            log.error("Monto distinto en boleta {}: esperado {}, Transbank {}", boleta.getId(), esperado, r.monto());
            rechazar(boleta, "El monto autorizado no coincide con el pedido.");
        } else {
            rechazar(boleta, "El pago fue rechazado.");
        }
        return boleta;
    }

    /** Paso 3 (cliente canceló en el formulario o hubo un error ahí). */
    @Transactional
    public Boleta anularPorToken(String token, String motivo) {
        Boleta boleta = buscarPorToken(token);
        if (boleta.getEstado() == EstadoBoleta.PENDIENTE_PAGO) {
            rechazar(boleta, motivo);
        }
        return boleta;
    }

    /** Paso 3 (se acabó el tiempo en el formulario: Transbank solo devuelve la orden de compra). */
    @Transactional
    public Boleta anularPorOrden(String ordenCompra, String motivo) {
        if (ordenCompra == null || !ordenCompra.startsWith(PREFIJO_ORDEN)) {
            throw new RecursoNoEncontradoException("Orden de compra desconocida");
        }
        Long id;
        try {
            id = Long.valueOf(ordenCompra.substring(PREFIJO_ORDEN.length()));
        } catch (NumberFormatException e) {
            throw new RecursoNoEncontradoException("Orden de compra desconocida");
        }
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden de compra desconocida"));
        if (boleta.getEstado() == EstadoBoleta.PENDIENTE_PAGO) {
            rechazar(boleta, motivo);
        }
        return boleta;
    }

    /** Paso 4: el frontend consulta cómo terminó el pago. El token es secreto y de un solo pedido. */
    @Transactional(readOnly = true)
    public BoletaResponse obtenerPorToken(String token) {
        return BoletaResponse.desde(buscarPorToken(token));
    }

    /** Libera el stock de los pagos abandonados (el cliente cerró la pestaña y nunca volvió). */
    @Scheduled(fixedDelayString = "PT5M", initialDelayString = "PT1M")
    @Transactional
    public void expirarPendientes() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(MINUTOS_EXPIRACION);
        for (Boleta b : boletaRepository.findByEstadoAndFechaBefore(EstadoBoleta.PENDIENTE_PAGO, limite)) {
            rechazar(b, "El pago con Onepay no se completó a tiempo.");
        }
    }

    // ---------- Apoyo ----------

    private void rechazar(Boleta boleta, String motivo) {
        boletaService.devolverStock(boleta);
        boleta.setEstado(EstadoBoleta.RECHAZADA);
        boleta.setMotivoRechazo(motivo);
    }

    private Boleta buscarPorToken(String token) {
        if (token == null || token.isBlank()) {
            throw new RecursoNoEncontradoException("Pago no encontrado");
        }
        return boletaRepository.findByPagoToken(token)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));
    }

    private static String quitarSlashFinal(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
