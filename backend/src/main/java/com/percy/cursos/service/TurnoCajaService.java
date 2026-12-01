package com.percy.cursos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.percy.cursos.dto.AperturaCajaRequest;
import com.percy.cursos.dto.CierreCajaRequest;
import com.percy.cursos.dto.ResumenPendientesCajaDTO;
import com.percy.cursos.exception.ConflictException;
import com.percy.cursos.exception.ResourceNotFoundException;
import com.percy.cursos.model.Pedido;
import com.percy.cursos.model.TurnoCaja;
import com.percy.cursos.model.Usuario;
import com.percy.cursos.repository.PedidoRepository;
import com.percy.cursos.repository.TurnoCajaRepository;

@Service
@Transactional
public class TurnoCajaService {

    private final TurnoCajaRepository turnoCajaRepository;
    private final PedidoRepository pedidoRepository;

    public TurnoCajaService(TurnoCajaRepository turnoCajaRepository, PedidoRepository pedidoRepository) {
        this.turnoCajaRepository = turnoCajaRepository;
        this.pedidoRepository = pedidoRepository;
    }

    private static String soles(BigDecimal monto) {
        return "S/ " + (monto != null ? monto : BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    // Cuentas sin cobrar: comandas activas en mesa (una por mesa) y ventas rápidas pendientes
    @Transactional(readOnly = true)
    public ResumenPendientesCajaDTO obtenerResumenPendientes() {
        List<String> detalle = new ArrayList<>();

        List<Pedido> enMesas = pedidoRepository.findActivosEnMesas();
        Set<Integer> mesas = new LinkedHashSet<>();
        for (Pedido p : enMesas) {
            if (mesas.add(p.getMesa().getId())) {
                detalle.add(p.getMesa().getNumeroMesa() + " (" + soles(p.getTotalAcumulado()) + ")");
            }
        }

        List<Pedido> rapidas = pedidoRepository.findVentasRapidasPendientes();
        for (Pedido p : rapidas) {
            String ref = p.getReferenciaCliente() != null ? " · " + p.getReferenciaCliente() : "";
            detalle.add("Venta Rápida #" + p.getId() + ref + " (" + soles(p.getTotalAcumulado()) + ")");
        }

        return new ResumenPendientesCajaDTO(mesas.size(), rapidas.size(), detalle);
    }

    @Transactional(readOnly = true)
    public TurnoCaja obtenerTurnoActual() {
        return turnoCajaRepository.findTurnoAbierto()
                .orElseThrow(() -> new ResourceNotFoundException("No hay ningún turno de caja abierto en este momento"));
    }

    @Transactional(readOnly = true)
    public boolean hayTurnoAbierto() {
        return turnoCajaRepository.findTurnoAbierto().isPresent();
    }

    @Transactional(readOnly = true)
    public List<TurnoCaja> listarHistorial() {
        return turnoCajaRepository.findAll();
    }

    public TurnoCaja abrirTurno(Usuario cajero, AperturaCajaRequest req) {
        if (hayTurnoAbierto()) {
            throw new ConflictException("Ya existe un turno de caja abierto actualmente en JaranaBar");
        }

        TurnoCaja turno = new TurnoCaja(cajero, req.getFondoInicial());
        return turnoCajaRepository.save(turno);
    }

    public void acumularVentaEnTurno(TurnoCaja turno, String metodoPago, BigDecimal monto) {
        if ("EFECTIVO".equalsIgnoreCase(metodoPago)) {
            turno.setTotalEfectivoSistema(turno.getTotalEfectivoSistema().add(monto));
        } else if ("YAPE".equalsIgnoreCase(metodoPago) || "PLIN".equalsIgnoreCase(metodoPago)) {
            turno.setTotalYapeSistema(turno.getTotalYapeSistema().add(monto));
        } else if ("TARJETA".equalsIgnoreCase(metodoPago)) {
            turno.setTotalTarjetaSistema(turno.getTotalTarjetaSistema().add(monto));
        }
        turnoCajaRepository.save(turno);
    }

    // Anulación de venta: descuenta del turno lo que se había acumulado por ese método de pago
    public void revertirVentaEnTurno(TurnoCaja turno, String metodoPago, BigDecimal monto) {
        acumularVentaEnTurno(turno, metodoPago, monto.negate());
    }

    public TurnoCaja cerrarTurnoConArqueoCiego(CierreCajaRequest req) {
        TurnoCaja turno = obtenerTurnoActual();

        // Candado: no cerrar con cuentas abiertas salvo confirmación explícita del cajero
        ResumenPendientesCajaDTO pendientes = obtenerResumenPendientes();
        if (pendientes.hayPendientes() && !Boolean.TRUE.equals(req.getForzarCierre())) {
            throw new ConflictException("Aún hay cuentas pendientes por liquidar (" + pendientes.getMesasAbiertas()
                    + " mesas abiertas, " + pendientes.getVentasRapidasPendientes()
                    + " ventas rápidas). Cóbralas antes de cerrar o confirma el cierre forzado.");
        }

        turno.setFechaCierre(LocalDateTime.now());
        turno.setConteoEfectivoCiego(req.getConteoEfectivoCiego());

        // Efectivo esperado = Fondo inicial de sencillo + Ventas cobradas en efectivo
        BigDecimal efectivoEsperado = turno.getFondoInicial().add(turno.getTotalEfectivoSistema());

        // Diferencia = Conteo Físico Real - Efectivo Esperado por el Sistema
        BigDecimal diferencia = req.getConteoEfectivoCiego().subtract(efectivoEsperado);
        turno.setDiferencia(diferencia);
        turno.setEstado("CERRADO");

        return turnoCajaRepository.save(turno);
    }
}
