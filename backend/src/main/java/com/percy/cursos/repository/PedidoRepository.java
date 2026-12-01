package com.percy.cursos.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.Pedido;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByEstado(String estado);
    List<Pedido> findByTipoPedido(String tipoPedido);
    boolean existsByMesaId(Integer mesaId);

    // Comanda activa de una mesa (no pagada ni anulada)
    @Query("SELECT p FROM Pedido p WHERE p.mesa.id = :mesaId AND p.estado NOT IN ('PAGADO', 'ANULADO')")
    Optional<Pedido> findActivoPorMesa(@Param("mesaId") Integer mesaId);

    // Comandas activas de todas las mesas (panel de salón en vivo); ENTREGADO sigue activa hasta cobrarse
    @Query("SELECT p FROM Pedido p WHERE p.mesa IS NOT NULL AND p.estado NOT IN ('PAGADO', 'ANULADO')")
    List<Pedido> findActivosEnMesas();

    List<Pedido> findByFechaHoraAperturaBetween(LocalDateTime inicio, LocalDateTime fin);

    // Ventas rápidas (sin mesa) aún no cobradas ni anuladas
    @Query("SELECT p FROM Pedido p WHERE p.tipoPedido = 'VENTA_RAPIDA' AND p.estado NOT IN ('PAGADO', 'ANULADO') ORDER BY p.fechaHoraApertura DESC")
    List<Pedido> findVentasRapidasPendientes();
}
