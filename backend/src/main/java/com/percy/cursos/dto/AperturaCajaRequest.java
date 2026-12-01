package com.percy.cursos.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class AperturaCajaRequest {

    @NotNull(message = "El fondo inicial en efectivo es obligatorio")
    @PositiveOrZero(message = "El fondo inicial no puede ser negativo")
    private BigDecimal fondoInicial;

    public AperturaCajaRequest() {}

    public AperturaCajaRequest(BigDecimal fondoInicial) {
        this.fondoInicial = fondoInicial;
    }

    public BigDecimal getFondoInicial() { return fondoInicial; }
    public void setFondoInicial(BigDecimal fondoInicial) { this.fondoInicial = fondoInicial; }
}
