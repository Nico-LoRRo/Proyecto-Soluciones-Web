package com.percy.cursos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Bitácora de anulaciones autorizadas con PIN de Administrador: guarda el motivo, quién lo pidió,
 * quién lo autorizó y el monto, porque el ítem anulado se elimina de la comanda.
 */
@Entity
@Table(name = "anulaciones")
public class Anulacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 10)
    private String tipo; // ITEM, COMANDA, VENTA

    // Referencia simple (sin FK) para que la bitácora sobreviva aunque cambie la comanda
    @Column(name = "pedido_id", nullable = false)
    private Integer pedidoId;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto; // Solo en anulaciones de ítem

    private Integer cantidad; // Solo en anulaciones de ítem

    @Column(name = "monto_anulado", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoAnulado;

    @Column(nullable = false, length = 200)
    private String motivo;

    @ManyToOne
    @JoinColumn(name = "autorizado_por_id", nullable = false)
    private Usuario autorizadoPor; // Administrador dueño del PIN

    @ManyToOne
    @JoinColumn(name = "solicitado_por_id", nullable = false)
    private Usuario solicitadoPor; // Usuario con sesión que pidió la anulación

    // Solo en anulaciones de venta: número del comprobante anulado (p. ej. B001-00000012)
    @Column(length = 20)
    private String comprobante;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @PrePersist
    public void prePersist() {
        if (this.fechaHora == null) {
            this.fechaHora = LocalDateTime.now();
        }
    }

    public Anulacion() {}

    public Anulacion(String tipo, Integer pedidoId, Producto producto, Integer cantidad, BigDecimal montoAnulado,
            String motivo, Usuario autorizadoPor, Usuario solicitadoPor) {
        this.tipo = tipo;
        this.pedidoId = pedidoId;
        this.producto = producto;
        this.cantidad = cantidad;
        this.montoAnulado = montoAnulado != null ? montoAnulado : BigDecimal.ZERO;
        this.motivo = motivo;
        this.autorizadoPor = autorizadoPor;
        this.solicitadoPor = solicitadoPor;
        this.fechaHora = LocalDateTime.now();
    }

    public Integer getId() { return id; }
    public String getTipo() { return tipo; }
    public Integer getPedidoId() { return pedidoId; }
    public Producto getProducto() { return producto; }
    public Integer getCantidad() { return cantidad; }
    public BigDecimal getMontoAnulado() { return montoAnulado; }
    public String getMotivo() { return motivo; }
    public Usuario getAutorizadoPor() { return autorizadoPor; }
    public Usuario getSolicitadoPor() { return solicitadoPor; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getComprobante() { return comprobante; }
    public void setComprobante(String comprobante) { this.comprobante = comprobante; }
}
