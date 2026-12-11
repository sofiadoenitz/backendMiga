package com.example.backendMiga.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TipoEntregaConverter implements AttributeConverter<TipoEntrega, String> {

    @Override
    public String convertToDatabaseColumn(TipoEntrega attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public TipoEntrega convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return switch (dbData.trim().toUpperCase()) {
            case "DESPACHO", "DOMICILIO" -> TipoEntrega.DESPACHO;
            case "RETIRO_EN_TIENDA", "RECOGIDA" -> TipoEntrega.RETIRO_EN_TIENDA;
            default -> TipoEntrega.valueOf(dbData.trim().toUpperCase());
        };
    }
}
