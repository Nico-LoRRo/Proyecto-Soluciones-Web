import { Producto } from './producto.model';
import { Usuario } from './usuario.model';

// Registro de GET /api/v1/auditoria/anulaciones (ítem, comanda o comprobante anulado con PIN de Administrador)
export interface Anulacion {
  id: number;
  tipo: 'ITEM' | 'COMANDA' | 'VENTA' | string;
  pedidoId: number;
  producto?: Producto | null;
  cantidad?: number | null;
  montoAnulado: number;
  motivo: string;
  autorizadoPor: Usuario;
  solicitadoPor: Usuario;
  fechaHora: string;
  comprobante?: string | null; // Solo en anulaciones de venta
}
