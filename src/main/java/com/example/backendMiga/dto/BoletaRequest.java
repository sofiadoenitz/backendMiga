package com.example.backendMiga.dto;

import java.time.LocalDate;
import java.util.List;

import com.example.backendMiga.model.TipoEntrega;
import com.example.backendMiga.validation.Patrones;

import jakarta.validation.*;
import jakarta.validation.constraints.*;

public record BoletaRequest(
        Long usuarioId,

        @Size(max = 50)
        String nombreCliente,

        @Size(max = 100)
        String apellidosCliente,

        @Size(max = 100)
        @Pattern(regexp = Patrones.CORREO_PERMITIDO, message = Patrones.MENSAJE_CORREO)
        String correoCliente,

        @NotNull(message = "El tipo de entrega es obligatorio")
        TipoEntrega tipoEntrega,

        @NotNull(message = "La fecha de entrega es obligatoria")
        LocalDate fechaEntrega,

        @Size(max = 300)
        String calle,

        @Size(max = 50)
        String departamento,

        @Size(max = 100)
        String region,

        @Size(max = 100)
        String comuna,

        @Size(max = 300)
        String indicaciones,

        @NotEmpty(message = "El carrito está vacío")
        List<@Valid ItemCompraRequest> items
){
}
