package com.example.backendMiga.model;
import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Código interno, ej: TC001. Mínimo 3 caracteres (se valida en el DTO). */
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    /** BigDecimal porque es dinero y el PDF permite decimales. 0 = producto gratis. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    /** Precio rebajado; solo se usa si enOferta = true. */
    @Column(precision = 12, scale = 2)
    private BigDecimal precioOferta;

    @Builder.Default
    @Column(nullable = false)
    private boolean enOferta = false;

    @Column(nullable = false)
    private Integer stock;

    /** Si stock <= stockCritico, el admin ve una alerta. Opcional. */
    private Integer stockCritico;

    /** Para cuántas personas alcanza, ej: 8, 15, 25. */
    private Integer porciones;

    /** ¿Se le puede escribir un mensaje (ej: "Feliz cumpleaños")? */
    @Builder.Default
    @Column(nullable = false)
    private boolean personalizable = false;

    /** Ej: "Contiene gluten, lácteos y frutos secos". */
    @Column(length = 300)
    private String alergenos;

    @Column(length = 500)
    private String imagen;

    /** Para "eliminar" sin borrar el historial de boletas que lo usan. */
    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    /** Muchos productos pertenecen a una categoría. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /** Precio que se cobra realmente: el de oferta si corresponde. */
    public BigDecimal getPrecioFinal() {
        return (enOferta && precioOferta != null) ? precioOferta : precio;
    }
}
