package com.percy.cursos.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.Merma;

@Repository
public interface MermaRepository extends JpaRepository<Merma, Integer> {
    List<Merma> findByProductoId(Integer productoId);
    List<Merma> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime inicio, LocalDateTime fin);
}
