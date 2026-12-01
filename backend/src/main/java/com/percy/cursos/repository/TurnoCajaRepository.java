package com.percy.cursos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.TurnoCaja;

@Repository
public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Integer> {
    // Busca el turno activo actual
    @Query("SELECT t FROM TurnoCaja t WHERE t.estado = 'ABIERTO' ORDER BY t.fechaApertura DESC")
    Optional<TurnoCaja> findTurnoAbierto();

    List<TurnoCaja> findByUsuarioIdOrderByFechaAperturaDesc(Integer usuarioId);
}
