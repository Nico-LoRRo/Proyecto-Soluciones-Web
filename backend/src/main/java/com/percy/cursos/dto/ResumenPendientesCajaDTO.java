package com.percy.cursos.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuentas aún sin cobrar al momento de cerrar caja (GET /api/v1/caja/resumen-pendientes).
 * Solo informa montos de cuentas abiertas: nunca expone los totales del sistema (arqueo ciego).
 */
public class ResumenPendientesCajaDTO {

    private int mesasAbiertas;
    private int ventasRapidasPendientes;
    // Ej. ["Mesa 01 (S/ 45.00)", "Venta Rápida #5 · Juan (S/ 22.00)"]
    private List<String> detalleCuentas = new ArrayList<>();

    public ResumenPendientesCajaDTO() {}

    public ResumenPendientesCajaDTO(int mesasAbiertas, int ventasRapidasPendientes, List<String> detalleCuentas) {
        this.mesasAbiertas = mesasAbiertas;
        this.ventasRapidasPendientes = ventasRapidasPendientes;
        this.detalleCuentas = detalleCuentas;
    }

    public boolean hayPendientes() {
        return mesasAbiertas > 0 || ventasRapidasPendientes > 0;
    }

    public int getMesasAbiertas() { return mesasAbiertas; }
    public void setMesasAbiertas(int mesasAbiertas) { this.mesasAbiertas = mesasAbiertas; }

    public int getVentasRapidasPendientes() { return ventasRapidasPendientes; }
    public void setVentasRapidasPendientes(int ventasRapidasPendientes) { this.ventasRapidasPendientes = ventasRapidasPendientes; }

    public List<String> getDetalleCuentas() { return detalleCuentas; }
    public void setDetalleCuentas(List<String> detalleCuentas) { this.detalleCuentas = detalleCuentas; }
}
