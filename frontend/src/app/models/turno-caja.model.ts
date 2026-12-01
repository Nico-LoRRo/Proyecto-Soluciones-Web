import { Usuario } from './usuario.model';

export type EstadoTurnoCaja = 'ABIERTO' | 'CERRADO';

export interface AperturaCajaRequest {
  fondoInicial: number;
}

export interface CierreCajaRequest {
  conteoEfectivoCiego: number;
  // Confirmación explícita para cerrar con cuentas aún sin cobrar
  forzarCierre?: boolean;
}

// GET /api/v1/caja/resumen-pendientes
export interface ResumenPendientesCaja {
  mesasAbiertas: number;
  ventasRapidasPendientes: number;
  detalleCuentas: string[];
}

export interface TurnoCaja {
  id: number;
  usuario: Pick<Usuario, 'id' | 'nombreCompleto' | 'username'> | Usuario;
  fechaApertura: string;
  fechaCierre?: string;
  fondoInicial: number;
  // null para roles distintos de Admin mientras el turno está abierto (arqueo ciego)
  totalEfectivoSistema: number | null;
  totalYapeSistema: number | null;
  totalTarjetaSistema: number | null;
  conteoEfectivoCiego?: number;
  diferencia?: number;
  estado: EstadoTurnoCaja | string;
}
