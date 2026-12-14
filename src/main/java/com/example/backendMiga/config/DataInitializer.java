package com.example.backendMiga.config;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;

import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.model.Categoria;
import com.example.backendMiga.model.DetalleBoleta;
import com.example.backendMiga.model.Producto;
import com.example.backendMiga.model.Rol;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.BoletaRepository;
import com.example.backendMiga.repository.CategoriaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import com.example.backendMiga.repository.UsuarioRepository;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor 
public class DataInitializer implements CommandLineRunner {
    private static final BigDecimal UMBRAL_EURO_LEGACY = new BigDecimal("500");
    private static final BigDecimal FACTOR_CLP = new BigDecimal("1000");

    private final BoletaRepository boletaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        relajarColumnasLegacy();
        estadoBoletaComoVarchar();
        if (usuarioRepository.count() == 0) {
            cargarUsuarios();
        }
        if (categoriaRepository.count() == 0) {
            cargarCatalogo();
        }
        migrarPreciosLegacyAClp();
    }

    private void relajarColumnasLegacy() {
        Map<String, Set<String>> columnasActuales = Map.of(
                "boleta", Set.of("id", "fecha", "usuario_id", "nombre_cliente", "apellidos_cliente", "correo_cliente",
                        "tipo_entrega", "fecha_entrega", "calle", "departamento", "region", "comuna",
                        "indicaciones", "total", "estado"),
                "detalle_boleta", Set.of("id", "boleta_id", "producto_id", "cantidad", "precio_unitario",
                        "subtotal", "mensaje_personalizado"),
                "producto", Set.of("id", "codigo", "nombre", "descripcion", "precio", "precio_oferta", "en_oferta",
                        "stock", "stock_critico", "porciones", "personalizable", "alergenos", "imagen",
                        "activo", "categoria_id")
        );
        for (Map.Entry<String, Set<String>> entry : columnasActuales.entrySet()) {
            String tabla = entry.getKey();
            Set<String> permitidas = entry.getValue();
            List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? "
                            + "AND IS_NULLABLE = 'NO' AND COLUMN_DEFAULT IS NULL "
                            + "AND EXTRA NOT LIKE '%auto_increment%'",
                    tabla
            );
            for (Map<String, Object> col : cols) {
                String nombre = String.valueOf(col.get("COLUMN_NAME"));
                String tipo = String.valueOf(col.get("COLUMN_TYPE"));
                if (!permitidas.contains(nombre.toLowerCase())) {
                    jdbcTemplate.execute("ALTER TABLE `" + tabla + "` MODIFY COLUMN `" + nombre + "` " + tipo + " NULL");
                }
            }
        }
    }

    /**
     * Hibernate crea los @Enumerated en MySQL como ENUM('PAGADA', ...) y ddl-auto=update no los amplía.
     * Se pasan a VARCHAR para admitir estados nuevos (PENDIENTE_PAGO de Onepay).
     */
    private void estadoBoletaComoVarchar() {
        List<String> tipos = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'boleta' "
                        + "AND COLUMN_NAME IN ('estado', 'metodo_pago') AND DATA_TYPE = 'enum'",
                String.class);
        for (String columna : tipos) {
            String nulo = "estado".equalsIgnoreCase(columna) ? "NOT NULL" : "NULL";
            jdbcTemplate.execute("ALTER TABLE `boleta` MODIFY COLUMN `" + columna + "` VARCHAR(20) " + nulo);
        }
    }

    private void migrarPreciosLegacyAClp() {
        for (Producto p : productoRepository.findAll()) {
            if (esMontoLegacy(p.getPrecio())) {
                p.setPrecio(p.getPrecio().multiply(FACTOR_CLP));
            }
            if (esMontoLegacy(p.getPrecioOferta())) {
                p.setPrecioOferta(p.getPrecioOferta().multiply(FACTOR_CLP));
            }
        }
        for (Boleta b : boletaRepository.findAll()) {
            if (esMontoLegacy(b.getTotal())) {
                b.setTotal(b.getTotal().multiply(FACTOR_CLP));
                for (DetalleBoleta d : b.getDetalles()) {
                    if (esMontoLegacy(d.getPrecioUnitario())) {
                        d.setPrecioUnitario(d.getPrecioUnitario().multiply(FACTOR_CLP));
                    }
                    if (esMontoLegacy(d.getSubtotal())) {
                        d.setSubtotal(d.getSubtotal().multiply(FACTOR_CLP));
                    }
                }
            }
        }
    }

    private static boolean esMontoLegacy(BigDecimal monto) {
        return monto != null && monto.compareTo(BigDecimal.ZERO) > 0 && monto.compareTo(UMBRAL_EURO_LEGACY) < 0;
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
