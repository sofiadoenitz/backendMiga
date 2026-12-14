package com.example.backendMiga.model;

public enum EstadoBoleta {
    /** Pedido creado y esperando la confirmación de Onepay/Webpay. El stock queda reservado. */
    PENDIENTE_PAGO,
    PAGADA,
    RECHAZADA,
    EN_PREPARACION,
    ENTREGADA
}
