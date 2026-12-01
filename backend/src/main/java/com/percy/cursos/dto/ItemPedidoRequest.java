package com.percy.cursos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ItemPedidoRequest {

    @NotNull(message = "El ID del producto es obligatorio")
    private Integer productoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima a pedir es 1")
    private Integer cantidad;

    private String notasPreparacion; // ej: "sin hielo", "vaso escarchado"

    public ItemPedidoRequest() {}

    public ItemPedidoRequest(Integer productoId, Integer cantidad, String notasPreparacion) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.notasPreparacion = notasPreparacion;
    }

    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public String getNotasPreparacion() { return notasPreparacion; }
    public void setNotasPreparacion(String notasPreparacion) { this.notasPreparacion = notasPreparacion; }
}
