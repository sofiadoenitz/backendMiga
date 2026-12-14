package com.example.backendMiga.model;

/** Medio con el que se pagó la boleta. */
public enum MetodoPago {
    /** Pago con tarjeta simulado en el checkout (flujo original). */
    TARJETA,
    /** Billetera Onepay de Transbank (se paga a través del formulario de Webpay Plus). */
    ONEPAY
}
