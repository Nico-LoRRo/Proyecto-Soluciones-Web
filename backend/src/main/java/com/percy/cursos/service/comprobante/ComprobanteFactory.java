package com.percy.cursos.service.comprobante;

import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Component;
import com.percy.cursos.dto.CobrarVentaRequest;
import com.percy.cursos.exception.BadRequestException;
import com.percy.cursos.model.Venta;

/**
 * Patrón Factory: centraliza la creación de comprobantes de venta.
 * Según el tipo pedido (BOLETA, FACTURA o TICKET_VENTA) devuelve una Venta ya configurada con su
 * serie propia y los datos del cliente validados. VentaService no conoce las reglas de cada tipo:
 * solo pide el comprobante a la fábrica y le asigna el correlativo de esa serie.
 */
@Component
public class ComprobanteFactory {

    public static final String BOLETA = "BOLETA";
    public static final String FACTURA = "FACTURA";
    public static final String TICKET = "TICKET_VENTA";

    public static final String SERIE_BOLETA = "B001";
    public static final String SERIE_FACTURA = "F001";
    public static final String SERIE_TICKET = "T001";

    // Desde este monto la boleta debe identificar al cliente con DNI y nombre (regla SUNAT)
    public static final BigDecimal MONTO_BOLETA_CON_DNI = new BigDecimal("700.00");

    private static final String PATRON_DNI = "\\d{8}";
    private static final String PATRON_RUC = "(10|15|17|20)\\d{9}";

    public Venta crear(String tipo, CobrarVentaRequest req, BigDecimal total) {
        String tipoNormalizado = tipo == null || tipo.isBlank() ? BOLETA : tipo.trim().toUpperCase(Locale.ROOT);
        return switch (tipoNormalizado) {
            case BOLETA -> crearBoleta(req, total);
            case FACTURA -> crearFactura(req);
            case TICKET -> crearTicket();
            default -> throw new BadRequestException("Tipo de comprobante no válido: " + tipo
                    + ". Usa BOLETA, FACTURA o TICKET_VENTA");
        };
    }

    // Boleta: cliente opcional; con DNI exige nombre y desde S/ 700 ambos son obligatorios
    private Venta crearBoleta(CobrarVentaRequest req, BigDecimal total) {
        String dni = limpiar(req.getDocumentoCliente());
        String nombre = limpiar(req.getNombreCliente());

        if (dni != null && !dni.matches(PATRON_DNI)) {
            throw new BadRequestException("El DNI del cliente debe tener 8 dígitos");
        }
        if (dni != null && nombre == null) {
            throw new BadRequestException("Ingresa el nombre del cliente para la boleta con DNI");
        }
        if (total != null && total.compareTo(MONTO_BOLETA_CON_DNI) >= 0 && dni == null) {
            throw new BadRequestException("Las boletas desde S/ 700.00 requieren el DNI y el nombre del cliente");
        }

        Venta venta = base(BOLETA, SERIE_BOLETA);
        if (dni != null) {
            venta.setTipoDocumentoCliente("DNI");
            venta.setNumeroDocumentoCliente(dni);
        }
        venta.setNombreCliente(nombre);
        return venta;
    }

    // Factura: RUC válido y razón social obligatorios; la dirección fiscal es opcional
    private Venta crearFactura(CobrarVentaRequest req) {
        String ruc = limpiar(req.getDocumentoCliente());
        String razonSocial = limpiar(req.getNombreCliente());

        if (ruc == null || !ruc.matches(PATRON_RUC)) {
            throw new BadRequestException("La factura requiere un RUC válido de 11 dígitos (empieza en 10, 15, 17 o 20)");
        }
        if (razonSocial == null) {
            throw new BadRequestException("La factura requiere la razón social del cliente");
        }

        Venta venta = base(FACTURA, SERIE_FACTURA);
        venta.setTipoDocumentoCliente("RUC");
        venta.setNumeroDocumentoCliente(ruc);
        venta.setNombreCliente(razonSocial);
        venta.setDireccionCliente(limpiar(req.getDireccionCliente()));
        return venta;
    }

    // Ticket interno: no identifica al cliente
    private Venta crearTicket() {
        return base(TICKET, SERIE_TICKET);
    }

    private Venta base(String tipo, String serie) {
        Venta venta = new Venta();
        venta.setTipoComprobante(tipo);
        venta.setSerieComprobante(serie);
        venta.setEstado("EMITIDA");
        return venta;
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
