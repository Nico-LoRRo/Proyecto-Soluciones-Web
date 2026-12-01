package com.percy.cursos.dto;

import jakarta.validation.constraints.NotBlank;

public class CambiarEstadoDetalleRequest {

    @NotBlank(message = "El nuevo estado de preparación es obligatorio (PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO)")
    private String estadoPreparacion;

    public CambiarEstadoDetalleRequest() {}

    public CambiarEstadoDetalleRequest(String estadoPreparacion) {
        this.estadoPreparacion = estadoPreparacion;
    }

    public String getEstadoPreparacion() { return estadoPreparacion; }
    public void setEstadoPreparacion(String estadoPreparacion) { this.estadoPreparacion = estadoPreparacion; }
}
