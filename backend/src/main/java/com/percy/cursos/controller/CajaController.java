package com.percy.cursos.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.percy.cursos.dto.AperturaCajaRequest;
import com.percy.cursos.dto.CierreCajaRequest;
import com.percy.cursos.dto.ResumenPendientesCajaDTO;
import com.percy.cursos.exception.ResourceNotFoundException;
import com.percy.cursos.model.TurnoCaja;
import com.percy.cursos.model.Usuario;
import com.percy.cursos.repository.UsuarioRepository;
import com.percy.cursos.service.TurnoCajaService;
import jakarta.validation.Valid;

/**
 * Controlador REST para el control de turnos de caja y arqueo ciego en JaranaBar.
 * Base URL: /api/v1/caja
 */
@RestController
@RequestMapping("/api/v1/caja")
public class CajaController {

    private final TurnoCajaService turnoCajaService;
    private final UsuarioRepository usuarioRepository;

    public CajaController(TurnoCajaService turnoCajaService, UsuarioRepository usuarioRepository) {
        this.turnoCajaService = turnoCajaService;
        this.usuarioRepository = usuarioRepository;
    }

    // 1. Obtener la sesión de caja activa actual
    // Arqueo ciego: solo el Administrador ve los totales del sistema mientras el turno está abierto
    @GetMapping("/turno-actual")
    public ResponseEntity<TurnoCaja> obtenerTurnoActual(Authentication authentication) {
        return ResponseEntity.ok(vistaSegunRol(turnoCajaService.obtenerTurnoActual(), authentication));
    }

    // 2. Verificar si existe una sesión de caja abierta en este momento
    @GetMapping("/hay-turno-abierto")
    public ResponseEntity<Map<String, Boolean>> hayTurnoAbierto() {
        boolean abierto = turnoCajaService.hayTurnoAbierto();
        return ResponseEntity.ok(Map.of("abierto", abierto));
    }

    // 3. Listar historial de turnos pasados con sus diferencias de arqueo (Admin o Cajero)
    @GetMapping("/historial")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAJERO')")
    public ResponseEntity<List<TurnoCaja>> listarHistorial(Authentication authentication) {
        List<TurnoCaja> historial = turnoCajaService.listarHistorial().stream()
                .map(t -> vistaSegunRol(t, authentication))
                .toList();
        return ResponseEntity.ok(historial);
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    // Copia no administrada del turno sin los totales del sistema (no modifica la entidad persistida).
    // Se aplica solo a turnos ABIERTOS y a usuarios que no son Administrador.
    private TurnoCaja vistaSegunRol(TurnoCaja t, Authentication authentication) {
        if (esAdmin(authentication) || !"ABIERTO".equalsIgnoreCase(t.getEstado())) {
            return t;
        }
        TurnoCaja vista = new TurnoCaja();
        vista.setId(t.getId());
        vista.setUsuario(t.getUsuario());
        vista.setFechaApertura(t.getFechaApertura());
        vista.setFondoInicial(t.getFondoInicial());
        vista.setEstado(t.getEstado());
        vista.setTotalEfectivoSistema(null);
        vista.setTotalYapeSistema(null);
        vista.setTotalTarjetaSistema(null);
        return vista;
    }

    // 3b. Cuentas sin cobrar antes de cerrar turno (mesas con comanda activa y ventas rápidas pendientes)
    @GetMapping("/resumen-pendientes")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAJERO')")
    public ResponseEntity<ResumenPendientesCajaDTO> resumenPendientes() {
        return ResponseEntity.ok(turnoCajaService.obtenerResumenPendientes());
    }

    // 4. Apertura de caja con fondo inicial en sencillo
    @PostMapping("/abrir")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAJERO')")
    public ResponseEntity<TurnoCaja> abrirTurno(
            @Valid @RequestBody AperturaCajaRequest req,
            Authentication authentication) {
        Usuario cajero = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Cajero no encontrado: " + authentication.getName()));

        TurnoCaja turno = turnoCajaService.abrirTurno(cajero, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(turno);
    }

    // 5. Cierre de turno con arqueo ciego (calcula la diferencia sin revelar lo esperado)
    @PostMapping("/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN', 'CAJERO')")
    public ResponseEntity<TurnoCaja> cerrarTurno(@Valid @RequestBody CierreCajaRequest req) {
        TurnoCaja cerrado = turnoCajaService.cerrarTurnoConArqueoCiego(req);
        return ResponseEntity.ok(cerrado);
    }
}