package com.example.backendMiga.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backendMiga.model.Boleta;
import com.example.backendMiga.model.EstadoBoleta;

public interface BoletaRepository extends JpaRepository<Boleta, Long>{
  /** Listado de órdenes del admin, de la más reciente a la más antigua. */
    List<Boleta> findAllByOrderByFechaDesc();

    /** "Mis compras" del cliente e historial del usuario en el admin. */
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    /** Boleta asociada a una transacción Onepay/Webpay. */
    Optional<Boleta> findByPagoToken(String pagoToken);

    /** Pagos que quedaron a medias (el cliente cerró la pestaña, etc.). */
    List<Boleta> findByEstadoAndFechaBefore(EstadoBoleta estado, LocalDateTime limite);
}
