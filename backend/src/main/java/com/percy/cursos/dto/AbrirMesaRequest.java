package com.percy.cursos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AbrirMesaRequest {

    @NotNull(message = "El número de comensales es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 cliente en la mesa")
    private Integer numeroComensales = 1;

    public AbrirMesaRequest() {}

    public AbrirMesaRequest(Integer numeroComensales) {
        this.numeroComensales = numeroComensales;
    }

    public Integer getNumeroComensales() { return numeroComensales; }
    public void setNumeroComensales(Integer numeroComensales) { this.numeroComensales = numeroComensales; }
}
