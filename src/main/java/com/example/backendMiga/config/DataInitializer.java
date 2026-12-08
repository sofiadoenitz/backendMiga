package com.example.backendMiga.config;

import java.math.BigDecimal;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;

import com.example.backendMiga.model.Categoria;
import com.example.backendMiga.model.Producto;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.CategoriaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import com.example.backendMiga.repository.UsuarioRepository;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor 
public class DataInitializer implements CommandLineRunner {
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            cargarUsuarios();
        }
        if (categoriaRepository.count() == 0) {
            cargarCatalogo();
        }
    }

    private void cargarUsuarios() {
        usuarioRepository.save(usuario("123456785", "Ana", "Pérez Soto", "admin@duoc.cl", "admin123", Rol.ADMIN));
        usuarioRepository.save(usuario("204567891", "Bruno", "Díaz Rojas", "vendedor@duoc.cl", "vende123", Rol.VENDEDOR));
        usuarioRepository.save(usuario("98765433", "Carla", "Muñoz Vera", "cliente@gmail.com", "cliente1", Rol.CLIENTE));
    }

    private Usuario usuario(String run, String nombre, String apellidos, String correo, String clave, Rol rol) {
        return Usuario.builder()
                .run(run)
                .nombre(nombre)
                .apellidos(apellidos)
                .correo(correo)
                .password(passwordEncoder.encode(clave))
                .region("Región Metropolitana de Santiago")
                .comuna("Santiago")
                .direccion("Av. Libertador Bernardo O'Higgins 1234")
                .rol(rol)
                .build();
    }

    private void cargarCatalogo() {
        Categoria tortas = categoria("Tortas", "Tortas para celebraciones, de 8 a 25 porciones");
        Categoria tartas = categoria("Tartas y Kuchen", "Tartas, pies y kuchen caseros");
        Categoria cupcakes = categoria("Cupcakes", "Cupcakes decorados, en caja de 6 unidades");
        Categoria galletas = categoria("Galletas", "Galletas artesanales por caja");
        Categoria saludables = categoria("Sin azúcar / Veganos", "Opciones sin azúcar, sin gluten o veganas");

        productoRepository.save(producto("TOR001", "Torta Tres Leches", "Bizcocho húmedo bañado en tres leches con merengue.",
                "24990", null, 10, 3, 15, true, "Gluten, lácteos, huevo", tortas));
        productoRepository.save(producto("TOR002", "Torta Selva Negra", "Bizcocho de chocolate, crema y guindas.",
                "27990", "23990", 8, 2, 15, true, "Gluten, lácteos, huevo", tortas));
        productoRepository.save(producto("TOR003", "Torta Mil Hojas Manjar", "Hojarasca crujiente con manjar y nueces.",
                "29990", null, 6, 2, 20, true, "Gluten, lácteos, frutos secos", tortas));
        productoRepository.save(producto("TAR001", "Kuchen de Frambuesa", "Masa sablé con crema pastelera y frambuesas.",
                "14990", null, 12, 4, 10, false, "Gluten, lácteos, huevo", tartas));
        productoRepository.save(producto("TAR002", "Pie de Limón", "Base crocante, crema de limón y merengue italiano.",
                "12990", "10990", 15, 5, 8, false, "Gluten, lácteos, huevo", tartas));
        productoRepository.save(producto("CUP001", "Cupcakes Red Velvet (6 un.)", "Caja de 6 cupcakes con frosting de queso crema.",
                "9990", null, 20, 5, 6, true, "Gluten, lácteos, huevo", cupcakes));
        productoRepository.save(producto("GAL001", "Galletas de Avena y Chips (12 un.)", "Galletas caseras de avena con chips de chocolate.",
                "5990", null, 30, 8, null, false, "Gluten, lácteos", galletas));
        productoRepository.save(producto("SAL001", "Torta Vegana de Chocolate", "Sin huevo ni lácteos, endulzada con dátiles.",
                "26990", null, 4, 2, 12, true, "Gluten, frutos secos", saludables));
        productoRepository.save(producto("SAL002", "Cheesecake Sin Azúcar", "Endulzado con stevia, con salsa de frutos rojos.",
                "21990", "18990", 5, 2, 10, false, "Lácteos, huevo", saludables));
    }

    private Categoria categoria(String nombre, String descripcion) {
        return categoriaRepository.save(Categoria.builder().nombre(nombre).descripcion(descripcion).build());
    }

    private Producto producto(String codigo, String nombre, String descripcion, String precio, String precioOferta,
                              int stock, int stockCritico, Integer porciones, boolean personalizable,
                              String alergenos, Categoria categoria) {
        return Producto.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(new BigDecimal(precio))
                .precioOferta(precioOferta != null ? new BigDecimal(precioOferta) : null)
                .enOferta(precioOferta != null)
                .stock(stock)
                .stockCritico(stockCritico)
                .porciones(porciones)
                .personalizable(personalizable)
                .alergenos(alergenos)
                .categoria(categoria)
                .build();
    }
}
