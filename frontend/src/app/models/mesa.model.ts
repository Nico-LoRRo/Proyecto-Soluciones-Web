export interface Mesa {
  id: number;
  numeroMesa: string;
  capacidad: number;
  estado: 'LIBRE' | 'OCUPADA' | 'PIDIENDO_CUENTA' | string;
}

export interface MesaDTO {
  id?: number;
  numeroMesa: string;
  capacidad: number;
  estado?: string;
}

export interface AbrirMesaRequest {
  numeroComensales: number;
}