package com.example.backendMiga.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import lombok.*;

@Entity 
@Table(name = "boleta")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
@Builder  
public class Boleta {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // --- Datos del comprador (se copian aunque tenga cuenta: es un registro histórico) ---
    @Column(nullable = false, length = 50)
    private String nombreCliente;

    @Column(nullable = false, length = 100)
    private String apellidosCliente;

    @Column(nullable = false, length = 100)
    private String correoCliente;

    // --- Entrega ---
    @Convert(converter = TipoEntregaConverter.class)
    @Column(nullable = false, length = 20)
    private TipoEntrega tipoEntrega;

    /** Día en que el cliente quiere su pedido. */
    @Column(nullable = false)
    private LocalDate fechaEntrega;

    @Column(length = 300)
    private String calle;

    @Column(length = 50)
    private String departamento;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(length = 300)
    private String indicaciones;

    // --- Totales y estado ---
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    // VARCHAR (no ENUM de MySQL) para poder agregar estados nuevos sin migrar la columna a mano.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EstadoBoleta estado;

    // --- Pago ---
    /** null en boletas antiguas (anteriores a Onepay): se consideran TARJETA. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20)
    private MetodoPago metodoPago;

    /** Token de la transacción Webpay/Onepay. Sirve para confirmar el pago y consultar el resultado. */
    @Column(length = 100, unique = true)
    private String pagoToken;

    /** Código de autorización que entrega Transbank cuando el pago se aprueba. */
    @Column(length = 20)
    private String codigoAutorizacion;

    /** Motivo cuando el pago no se completa o la orden se rechaza. */
    @Column(length = 300)
    private String motivoRechazo;

    /**
     * Una boleta tiene muchos detalles.
     * cascade = ALL: al guardar la boleta se guardan sus detalles.
     * orphanRemoval: si se quita un detalle de la lista, se borra de la BD.
     */
    @Builder.Default
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    /** Fecha automática al insertar. */
    @PrePersist
    void prePersist() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    /** Agrega un detalle manteniendo ambos lados de la relación sincronizados. */
    public void agregarDetalle(DetalleBoleta detalle) {
        detalle.setBoleta(this);
        detalles.add(detalle);
    }
}
