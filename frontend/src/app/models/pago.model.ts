export type MetodoPago = 'EFECTIVO' | 'YAPE' | 'PLIN' | 'TARJETA';

export interface ItemPagoRequest {
  metodoPago: MetodoPago | string;
  montoPagado: number;
  montoRecibido?: number;
  referenciaOperacion?: string;
}

export interface Pago {
  id: number;
  metodoPago: MetodoPago | string;
  montoPagado: number;
  montoRecibido?: number;
  vueltoEntregado?: number;
  referenciaOperacion?: string;
  fechaHoraPago: string;
}
