package com.example.backendMiga.model;

import jakarta.persistence.*;
import lombok.*;
@Entity 
@Table(name = "categoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    /** URL o ruta de la imagen. */
    @Column(length = 500)
    private String imagen;
}
