package com.percy.cursos.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.DetallePedido;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {
    List<DetallePedido> findByPedidoId(Integer pedidoId);

    // Cola FIFO de barra para el KDS (incluye ventas rápidas ya cobradas; ignora solo comandas anuladas)
    @Query("SELECT d FROM DetallePedido d WHERE d.estadoPreparacion IN ('PENDIENTE', 'EN_PREPARACION') AND d.pedido.estado <> 'ANULADO' ORDER BY d.fechaHoraEnvio ASC")
    List<DetallePedido> findColaBarraFifo();

    // Tragos recién despachados (LISTO) para que el mesero los vea en el KDS
    @Query("SELECT d FROM DetallePedido d WHERE d.estadoPreparacion = 'LISTO' AND d.pedido.estado <> 'ANULADO' AND d.fechaHoraEnvio >= :desde ORDER BY d.fechaHoraEnvio ASC")
    List<DetallePedido> findListosRecientes(@Param("desde") LocalDateTime desde);
}
