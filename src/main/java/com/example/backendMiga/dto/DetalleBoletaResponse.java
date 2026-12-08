package com.example.backendMiga.dto;

import java.math.BigDecimal;

import com.example.backendMiga.model.DetalleBoleta;

public record DetalleBoletaResponse(
        Long productoId,
        String productoCodigo,
        String productoNombre,
        String productoImagen,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal,
        String mensajePersonalizado
) {
    public static DetalleBoletaResponse desde(DetalleBoleta d) {
        return new DetalleBoletaResponse(
                d.getProducto().getId(),
                d.getProducto().getCodigo(),
                d.getProducto().getNombre(),
                d.getProducto().getImagen(),
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getSubtotal(),
                d.getMensajePersonalizado()
        );
    }
}