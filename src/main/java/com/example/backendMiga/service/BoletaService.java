package com.example.backendMiga.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backendMiga.dto.BoletaRequest;
import com.example.backendMiga.dto.BoletaResponse;
import com.example.backendMiga.dto.DetalleBoletaResponse;
import com.example.backendMiga.model.DetalleBoleta;
import com.example.backendMiga.dto.ItemCompraRequest;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.exception.ReglaNegocioException;
import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.model.EstadoBoleta;
import com.example.backendMiga.model.MetodoPago;
import com.example.backendMiga.model.Producto;
import com.example.backendMiga.model.TipoEntrega;
import com.example.backendMiga.model.Usuario;
import com.example.backendMiga.repository.BoletaRepository;
import com.example.backendMiga.repository.ProductoRepository;
import com.example.backendMiga.repository.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoletaService {
 /** Regla del negocio: las tortas con mensaje se piden con al menos 2 días de anticipación. */
    public static final int DIAS_ANTICIPACION_PERSONALIZADO = 2;

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Realiza una compra.
     * Es @Transactional: si algo falla (ej: falta stock en el 3er producto),
     * se deshace TODO, incluido el stock ya descontado de los productos anteriores.
     *
     * @param correoUsuario correo del usuario con sesión iniciada, o null si compra sin cuenta.
     */
    @Transactional
    public BoletaResponse comprar(BoletaRequest req, String correoUsuario) {
        Boleta boleta = construirBoleta(req, correoUsuario, EstadoBoleta.PAGADA, MetodoPago.TARJETA);
        return BoletaResponse.desde(boletaRepository.save(boleta));
    }

    /**
     * Valida el pedido, descuenta (reserva) el stock y arma la boleta con el estado indicado.
     * No la guarda: quien la llama decide cuándo hacerlo. Debe ejecutarse dentro de una transacción.
     * La usa también el pago con Onepay, que crea la boleta en PENDIENTE_PAGO.
     */
    @Transactional
    public Boleta construirBoleta(BoletaRequest req, String correoUsuario, EstadoBoleta estadoInicial, MetodoPago metodoPago) {
        Usuario usuario = (correoUsuario != null)
                ? usuarioRepository.findByCorreo(correoUsuario).orElse(null)
                : null;

        // 1. Datos del comprador: si inició sesión, lo que falte se completa con su cuenta.
        String nombre = primeroConTexto(req.nombreCliente(), usuario != null ? usuario.getNombre() : null);
        String apellidos = primeroConTexto(req.apellidosCliente(), usuario != null ? usuario.getApellidos() : null);
        String correo = primeroConTexto(req.correoCliente(), usuario != null ? usuario.getCorreo() : null);
        if (nombre == null || apellidos == null || correo == null) {
            throw new ReglaNegocioException("Debe indicar nombre, apellidos y correo del comprador");
        }

        // 2. Entrega.
        String calle = primeroConTexto(req.calle(), usuario != null ? usuario.getDireccion() : null);
        String region = primeroConTexto(req.region(), usuario != null ? usuario.getRegion() : null);
        String comuna = primeroConTexto(req.comuna(), usuario != null ? usuario.getComuna() : null);
        if (req.tipoEntrega() == TipoEntrega.DESPACHO && (calle == null || region == null || comuna == null)) {
            throw new ReglaNegocioException("Para despacho debe indicar calle, región y comuna");
        }
        LocalDate hoy = LocalDate.now();
        if (req.fechaEntrega().isBefore(hoy)) {
            throw new ReglaNegocioException("La fecha de entrega no puede ser anterior a hoy");
        }

        Boleta boleta = Boleta.builder()
                .usuario(usuario)
                .nombreCliente(nombre)
                .apellidosCliente(apellidos)
                .correoCliente(correo.toLowerCase())
                .tipoEntrega(req.tipoEntrega())
                .fechaEntrega(req.fechaEntrega())
                .calle(calle)
                .departamento(req.departamento())
                .region(region)
                .comuna(comuna)
                .indicaciones(req.indicaciones())
                .estado(estadoInicial)
                .metodoPago(metodoPago)
                .total(BigDecimal.ZERO)
                .build();

        // 3. Productos: validar, descontar stock y calcular el total en el backend.
        BigDecimal total = BigDecimal.ZERO;
        boolean llevaMensaje = false;

        for (ItemCompraRequest item : req.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.productoId()));

            if (!producto.isActivo()) {
                throw new ReglaNegocioException("El producto " + producto.getNombre() + " ya no está disponible");
            }
            if (producto.getStock() < item.cantidad()) {
                throw new ReglaNegocioException("Stock insuficiente para " + producto.getNombre()
                        + ". Disponible: " + producto.getStock());
            }

            String mensaje = (item.mensajePersonalizado() == null || item.mensajePersonalizado().isBlank())
                    ? null : item.mensajePersonalizado().trim();
            if (mensaje != null && !producto.isPersonalizable()) {
                throw new ReglaNegocioException("El producto " + producto.getNombre() + " no admite mensaje personalizado");
            }
            if (mensaje != null) {
                llevaMensaje = true;
            }

            producto.setStock(producto.getStock() - item.cantidad());

            BigDecimal precioUnitario = producto.getPrecioFinal(); // considera la oferta
            BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.cantidad()));
            total = total.add(subtotal);

            boleta.agregarDetalle(DetalleBoleta.builder()
                    .producto(producto)
                    .cantidad(item.cantidad())
                    .precioUnitario(precioUnitario)
                    .subtotal(subtotal)
                    .mensajePersonalizado(mensaje)
                    .build());
        }

        if (llevaMensaje && req.fechaEntrega().isBefore(hoy.plusDays(DIAS_ANTICIPACION_PERSONALIZADO))) {
            throw new ReglaNegocioException("Los productos con mensaje personalizado requieren "
                    + DIAS_ANTICIPACION_PERSONALIZADO + " días de anticipación");
        }

        boleta.setTotal(total);
        return boleta;
    }

    // ---------- Consultas ----------

    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByFechaDesc().stream().map(BoletaResponse::desde).toList();
    }

    public BoletaResponse obtener(Long id) {
        return BoletaResponse.desde(buscar(id));
    }

    public BoletaResponse obtenerParaUsuario(Long id, String correoUsuario) {
        Boleta boleta = buscar(id);
        boolean esDueno = boleta.getCorreoCliente().equalsIgnoreCase(correoUsuario)
                || (boleta.getUsuario() != null && boleta.getUsuario().getCorreo().equalsIgnoreCase(correoUsuario));
        if (!esDueno) {
            throw new RecursoNoEncontradoException("Boleta no encontrada: " + id);
        }
        return BoletaResponse.desde(boleta);
    }

    /** "Mis compras" del cliente con sesión iniciada. */
    public List<BoletaResponse> misCompras(String correoUsuario) {
        Usuario usuario = usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        return historialUsuario(usuario.getId());
    }

    /** Historial de compras de un usuario (vista admin/usuario/{id}/historial). */
    public List<BoletaResponse> historialUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId);
        }
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(BoletaResponse::desde).toList();
    }

    // ---------- Cambio de estado ----------

    /**
     * Reglas:
     * - Una orden ENTREGADA o RECHAZADA ya no se puede cambiar.
     * - Si se rechaza, se devuelve el stock de sus productos.
     */
    @Transactional
    public BoletaResponse cambiarEstado(Long id, EstadoBoleta nuevoEstado) {
        Boleta boleta = buscar(id);
        EstadoBoleta actual = boleta.getEstado();

        if (actual == EstadoBoleta.ENTREGADA || actual == EstadoBoleta.RECHAZADA) {
            throw new ReglaNegocioException("La orden ya está " + actual + " y no se puede modificar");
        }
        if (nuevoEstado == EstadoBoleta.PENDIENTE_PAGO) {
            throw new ReglaNegocioException("El estado PENDIENTE_PAGO lo asigna solo el proceso de pago");
        }
        if (actual == EstadoBoleta.PENDIENTE_PAGO && nuevoEstado != EstadoBoleta.RECHAZADA) {
            throw new ReglaNegocioException("La orden espera la confirmación de Onepay: solo se puede rechazar");
        }
        if (nuevoEstado == EstadoBoleta.RECHAZADA) {
            devolverStock(boleta);
        }
        boleta.setEstado(nuevoEstado);
        return BoletaResponse.desde(boleta);
    }

    // ---------- Apoyo ----------

    /** Devuelve al inventario las unidades de una boleta rechazada o cuyo pago no se completó. */
    @Transactional
    public void devolverStock(Boleta boleta) {
        for (DetalleBoleta detalle : boleta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }

    /** Devuelve el primer texto que no sea null ni vacío. */
    private static String primeroConTexto(String principal, String alternativo) {
        if (principal != null && !principal.isBlank()) {
            return principal.trim();
        }
        if (alternativo != null && !alternativo.isBlank()) {
            return alternativo.trim();
        }
        return null;
    }
}
