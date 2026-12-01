package com.percy.cursos.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.HistorialAcceso;

@Repository
public interface HistorialAccesoRepository extends JpaRepository<HistorialAcceso, Integer> {
    List<HistorialAcceso> findByUsuarioIdOrderByFechaHoraDesc(Integer usuarioId);
    List<HistorialAcceso> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime inicio, LocalDateTime fin);
}
