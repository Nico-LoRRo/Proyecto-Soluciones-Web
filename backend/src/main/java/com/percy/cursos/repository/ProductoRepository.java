package com.percy.cursos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByCategoriaIdAndDisponibleTrue(Integer categoriaId);
    List<Producto> findByDisponibleTrue();

    // Consulta JPQL para alerta dinámica: stock actual menor o igual al umbral mínimo configurado
    // Incluye los agotados (stock 0 => disponible=false), que son justamente los más urgentes de reponer
    @Query("SELECT p FROM Producto p WHERE p.stockActual <= p.stockMinimo ORDER BY p.stockActual ASC")
    List<Producto> findProductosConStockBajo();

    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))")
    List<Producto> buscarPorNombre(@Param("filtro") String filtro);
}
