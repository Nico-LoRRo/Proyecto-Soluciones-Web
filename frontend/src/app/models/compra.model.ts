import { Proveedor } from './proveedor.model';
import { DetalleCompra, ItemCompraRequest } from './detalle-compra.model';

export interface RegistrarCompraRequest {
  proveedorId: number;
  tipoComprobante?: string;
  numeroFactura: string;
  items: ItemCompraRequest[];
}

export interface Compra {
  id: number;
  proveedor: Proveedor;
  tipoComprobante: string;
  numeroFactura: string;
  fechaCompra: string;
  subtotal?: number;
  igv?: number;
  totalCompra: number;
  detalles: DetalleCompra[];
}

export type { DetalleCompra, ItemCompraRequest };
