package com.percy.cursos.controller;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.percy.cursos.model.Anulacion;
import com.percy.cursos.model.HistorialAcceso;
import com.percy.cursos.repository.AnulacionRepository;
import com.percy.cursos.service.HistorialAccesoService;

/**
 * Controlador REST para la auditoría de accesos e inicios de sesión en JaranaBar.
 * Base URL: /api/v1/auditoria
 */
@RestController
@RequestMapping("/api/v1/auditoria")
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {

    private final HistorialAccesoService historialAccesoService;
    private final AnulacionRepository anulacionRepository;

    public AuditoriaController(HistorialAccesoService historialAccesoService, AnulacionRepository anulacionRepository) {
        this.historialAccesoService = historialAccesoService;
        this.anulacionRepository = anulacionRepository;
    }

    // 4. Bitácora de anulaciones de ítems y comandas (motivo, monto, quién pidió y quién autorizó con PIN)
    @GetMapping("/anulaciones")
    public ResponseEntity<List<Anulacion>> listarAnulaciones() {
        return ResponseEntity.ok(anulacionRepository.findAllByOrderByFechaHoraDesc());
    }

    // 1. Listar bitácora forense completa de accesos (IP, método PASSWORD/PIN, fecha y resultado)
    @GetMapping
    public ResponseEntity<List<HistorialAcceso>> listarTodos() {
        return ResponseEntity.ok(historialAccesoService.listarTodos());
    }

    // 2. Filtrar historial de accesos de un empleado puntual por su ID
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<HistorialAcceso>> listarPorUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(historialAccesoService.listarPorUsuario(usuarioId));
    }

    // 3. Filtrar accesos por rango de fechas
    @GetMapping("/rango")
    public ResponseEntity<List<HistorialAcceso>> listarPorRangoFecha(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(historialAccesoService.listarPorRangoFecha(inicio, fin));
    }
}