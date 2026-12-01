import { Producto } from './producto.model';

export interface DetalleVenta {
  id: number;
  producto: Producto;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}
