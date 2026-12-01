import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { etiquetaComprobante, Venta } from '../../models/venta.model';

/**
 * Comprobante térmico imprimible (boleta, factura o ticket).
 * Recibe la venta con input() desde quien lo muestre: el modal de cobro (Caja › Cobrar)
 * o el panel lateral del historial (Caja › Comprobantes). Sus estilos están en styles.css
 * porque también los usa la regla @media print.
 */
@Component({
  selector: 'app-comprobante',
  imports: [DatePipe],
  templateUrl: './comprobante.html',
})
export class Comprobante {
  venta = input.required<Venta>();

  protected readonly etiqueta = etiquetaComprobante;
}
