package com.example.backendMiga.transbank;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.example.backendMiga.exception.ReglaNegocioException;


@Component
public class WebpayClient {

    private static final String URL_INTEGRACION = "https://webpay3gint.transbank.cl";
    private static final String URL_PRODUCCION = "https://webpay3g.transbank.cl";
    private static final String RUTA = "/rswebpaytransaction/api/webpay/v1.2/transactions";

    private final RestClient http;

    public WebpayClient(
            @Value("${app.transbank.ambiente:integracion}") String ambiente,
            @Value("${app.transbank.codigo-comercio:597055555532}") String codigoComercio,
            @Value("${app.transbank.api-key:579B532A7440BB0C9079DED94D31EA1615BACEB56610332264630D42D0A36B1C}") String apiKey) {
        String base = "produccion".equalsIgnoreCase(ambiente) ? URL_PRODUCCION : URL_INTEGRACION;
        this.http = RestClient.builder()
                .baseUrl(base + RUTA)
                .defaultHeader("Tbk-Api-Key-Id", codigoComercio)
                .defaultHeader("Tbk-Api-Key-Secret", apiKey)
                .build();
    }

    /** Transacción recién creada: el cliente debe ir a {@code url} enviando {@code token_ws}. */
    public record Transaccion(String token, String url) {
    }

    /** Resultado del commit. Aprobada solo si response_code = 0 y status = AUTHORIZED. */
    public record Resultado(int codigoRespuesta, String estado, String codigoAutorizacion, long monto, String tipoPago) {
        public boolean aprobada() {
            return codigoRespuesta == 0 && "AUTHORIZED".equals(estado);
        }
    }

    /**
     * Crea la transacción.
     * @param ordenCompra máx. 26 caracteres
     * @param sesionId    máx. 61 caracteres
     * @param monto       en pesos chilenos, sin decimales
     */
    public Transaccion crear(String ordenCompra, String sesionId, long monto, String urlRetorno) {
        Map<String, Object> cuerpo = Map.of(
                "buy_order", ordenCompra,
                "session_id", sesionId,
                "amount", monto,
                "return_url", urlRetorno);
        try {
            Map<?, ?> r = http.post()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .body(Map.class);
            if (r == null || r.get("token") == null || r.get("url") == null) {
                throw new ReglaNegocioException("Transbank no devolvió un token de pago");
            }
            return new Transaccion(String.valueOf(r.get("token")), String.valueOf(r.get("url")));
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No pudimos conectar con Onepay. Inténtalo de nuevo en unos minutos.");
        }
    }

    /** Confirma (commit) la transacción. Hay que llamarlo cuando el cliente vuelve del formulario. */
    public Resultado confirmar(String token) {
        try {
            Map<?, ?> r = http.put()
                    .uri("/{token}", token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(Map.class);
            if (r == null) {
                throw new ReglaNegocioException("Transbank no devolvió el resultado del pago");
            }
            return new Resultado(
                    numero(r.get("response_code"), -1),
                    r.get("status") != null ? String.valueOf(r.get("status")) : null,
                    r.get("authorization_code") != null ? String.valueOf(r.get("authorization_code")) : null,
                    numero(r.get("amount"), 0),
                    r.get("payment_type_code") != null ? String.valueOf(r.get("payment_type_code")) : null);
        } catch (RestClientException e) {
            throw new ReglaNegocioException("No pudimos confirmar el pago con Transbank");
        }
    }

    private static int numero(Object valor, int porDefecto) {
        return valor instanceof Number n ? n.intValue() : porDefecto;
    }
}
