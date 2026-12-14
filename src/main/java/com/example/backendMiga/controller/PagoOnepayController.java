package com.example.backendMiga.controller;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.PagoOnepayResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.service.OnepayService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/pagos/onepay")
@Tag(name = "Pago con Onepay", description = "Checkout pagando con la billetera Onepay de Transbank (vía Webpay Plus)")
public class PagoOnepayController {

    private final OnepayService onepayService;
    private final String frontendUrl;

    public PagoOnepayController(OnepayService onepayService,
                                @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl) {
        this.onepayService = onepayService;
        this.frontendUrl = frontendUrl.endsWith("/") ? frontendUrl.substring(0, frontendUrl.length() - 1) : frontendUrl;
    }

    @Operation(summary = "Iniciar pago con Onepay",
            description = "Crea la boleta en PENDIENTE_PAGO y la transacción en Transbank. "
                    + "El frontend debe enviar un form POST a 'url' con token_ws = 'token'.")
    @PostMapping("/iniciar")
    public ResponseEntity<PagoOnepayResponse> iniciar(@Valid @RequestBody BoletaRequest req, Principal principal) {
        String correo = (principal != null) ? principal.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(onepayService.iniciar(req, correo));
    }

    /**
     * URL de retorno que llama Transbank (GET o POST según el caso):
     * - token_ws                                   → el cliente terminó: se confirma el pago.
     * - TBK_TOKEN + TBK_ORDEN_COMPRA + TBK_ID_SESION → el cliente canceló.
     * - token_ws + TBK_TOKEN                       → error en el formulario.
     * - TBK_ORDEN_COMPRA + TBK_ID_SESION            → se agotó el tiempo.
     * Siempre termina redirigiendo al frontend.
     */
    @Operation(summary = "Retorno desde Transbank", description = "Uso interno de Transbank; redirige al frontend")
    @RequestMapping(value = "/retorno", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Void> retorno(
            @RequestParam(name = "token_ws", required = false) String tokenWs,
            @RequestParam(name = "TBK_TOKEN", required = false) String tbkToken,
            @RequestParam(name = "TBK_ORDEN_COMPRA", required = false) String tbkOrdenCompra) {
        Boleta boleta;
        try {
            if (tokenWs != null && tbkToken == null) {
                boleta = onepayService.confirmar(tokenWs);
            } else if (tbkToken != null) {
                boleta = onepayService.anularPorToken(tbkToken,
                        tokenWs != null ? "Ocurrió un error en el formulario de pago." : "Cancelaste el pago en Onepay.");
            } else if (tbkOrdenCompra != null) {
                boleta = onepayService.anularPorOrden(tbkOrdenCompra, "Se agotó el tiempo para pagar con Onepay.");
            } else {
                return redirigir("/compra/fallida?motivo=" + url("No recibimos respuesta de Transbank."));
            }
        } catch (RecursoNoEncontradoException e) {
            return redirigir("/compra/fallida?motivo=" + url("No encontramos el pedido asociado al pago."));
        }
        return redirigir("/compra/onepay?token=" + url(boleta.getPagoToken()));
    }

    @Operation(summary = "Resultado del pago", description = "El frontend lo consulta con el token al volver de Transbank")
    @GetMapping("/{token}")
    public BoletaResponse resultado(@PathVariable String token) {
        return onepayService.obtenerPorToken(token);
    }

    private ResponseEntity<Void> redirigir(String ruta) {
        return ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create(frontendUrl + ruta)).build();
    }

    private static String url(String valor) {
        return URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8);
    }
}
