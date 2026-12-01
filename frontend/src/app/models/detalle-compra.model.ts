import { Producto } from './producto.model';

export interface ItemCompraRequest {
  productoId: number;
  cantidad: number;
  costoUnitario: number;
}

export interface DetalleCompra {
  id: number;
  producto: Producto;
  cantidad: number;
  costoUnitario: number;
  subtotal: number;
}
