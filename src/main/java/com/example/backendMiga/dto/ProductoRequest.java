package com.example.backendMiga.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
            @NotBlank(message = "El código es obligatorio")
        @Size(min = 3, max = 50, message = "El código debe tener al menos 3 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
        String descripcion,

        @No
        tNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0", message = "El precio no puede ser negativo")
        BigDecimal precio,

        @DecimalMin(value = "0", message = "El precio de oferta no puede ser negativo")
        BigDecimal precioOferta,

        boolean enOferta,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Min(value = 0, message = "El stock crítico no puede ser negativo")
        Integer stockCritico,

        @Min(value = 1, message = "Las porciones deben ser al menos 1")
        Integer porciones,

        boolean personalizable,

        @Size(max = 300)
        String alergenos,

        @Size(max = 500)
        String imagen,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId
) {

}
