package com.example.backendMiga.dto;

import java.math.BigDecimal;

import com.example.backendMiga.model.Producto;

public record ProductoResponse(
            Long id,
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal precioOferta,
        boolean enOferta,
        BigDecimal precioFinal,
        Integer stock,
        Integer stockCritico,
        boolean stockBajo,
        Integer porciones,
        boolean personalizable,
        String alergenos,
        String imagen,
        boolean activo,
        Long categoriaId,
        String categoriaNombre
) {
    public static ProductoResponse desde(Producto p) {
        boolean stockBajo = p.getStockCritico() != null && p.getStock() <= p.getStockCritico();
        return new ProductoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getPrecioOferta(),
                p.isEnOferta(),
                p.getPrecioFinal(),
                p.getStock(),
                p.getStockCritico(),
                stockBajo,
                p.getPorciones(),
                p.isPersonalizable(),
                p.getAlergenos(),
                p.getImagen(),
                p.isActivo(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre()
        );
    }
}
