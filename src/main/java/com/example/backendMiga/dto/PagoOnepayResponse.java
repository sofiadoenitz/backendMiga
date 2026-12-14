package com.example.backendMiga.dto;

/**
 * Respuesta al iniciar un pago con Onepay.
 * El frontend debe enviar un formulario POST a {@code url} con el campo {@code token_ws = token}.
 */
public record PagoOnepayResponse(
        Long boletaId,
        String token,
        String url
) {
}
