package com.percy.cursos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.Anulacion;

@Repository
public interface AnulacionRepository extends JpaRepository<Anulacion, Integer> {
    List<Anulacion> findAllByOrderByFechaHoraDesc();
    List<Anulacion> findByPedidoIdOrderByFechaHoraDesc(Integer pedidoId);
}
