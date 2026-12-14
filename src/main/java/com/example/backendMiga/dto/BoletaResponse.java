package com.example.backendMiga.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.model.EstadoBoleta;
import com.example.backendMiga.model.MetodoPago;
import com.example.backendMiga.model.TipoEntrega;


public record BoletaResponse(
    Long id,
        LocalDateTime fecha,
        Long usuarioId,
        String nombreCliente,
        String apellidosCliente,
        String correoCliente,
        TipoEntrega tipoEntrega,
        LocalDate fechaEntrega,
        String calle,
        String departamento,
        String region,
        String comuna,
        String indicaciones,
        BigDecimal total,
        EstadoBoleta estado,
        MetodoPago metodoPago,
        String codigoAutorizacion,
        String motivoRechazo,
        List<DetalleBoletaResponse> detalles
) {
    public static BoletaResponse desde(Boleta b) {
        return new BoletaResponse(
                b.getId(),
                b.getFecha(),
                b.getUsuario() != null ? b.getUsuario().getId() : null,
                b.getNombreCliente(),
                b.getApellidosCliente(),
                b.getCorreoCliente(),
                b.getTipoEntrega(),
                b.getFechaEntrega(),
                b.getCalle(),
                b.getDepartamento(),
                b.getRegion(),
                b.getComuna(),
                b.getIndicaciones(),
                b.getTotal(),
                b.getEstado(),
                b.getMetodoPago() != null ? b.getMetodoPago() : MetodoPago.TARJETA,
                b.getCodigoAutorizacion(),
                b.getMotivoRechazo(),
                b.getDetalles().stream().map(DetalleBoletaResponse::desde).toList()
        );
    } 

}
