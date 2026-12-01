import { Producto } from './producto.model';

export type MotivoMerma = 'ROTURA' | 'VENCIMIENTO' | 'PREPARACION_ERRONEA';

export interface RegistrarMermaRequest {
  productoId: number;
  cantidad: number;
  motivo: MotivoMerma | string;
  observacion?: string;
}

export interface Merma {
  id: number;
  producto: Producto;
  cantidad: number;
  motivo: MotivoMerma | string;
  observacion?: string;
  fechaHora: string;
}
