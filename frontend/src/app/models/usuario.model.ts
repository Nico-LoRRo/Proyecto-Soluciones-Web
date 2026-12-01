export interface Usuario {
  id: number;
  nombreCompleto: string;
  username: string;
  pin?: string;
  tienePin?: boolean;
  rol: 'ROLE_ADMIN' | 'ROLE_MESERO' | 'ROLE_BARTENDER' | 'ROLE_CAJERO' | string;
  activo: boolean;
  fechaCreacion: string;
}

export interface UsuarioDTO {
  id?: number;
  nombreCompleto: string;
  username: string;
  password?: string;
  pin?: string;
  rol: string;
  activo?: boolean;
}

export interface PinLoginRequest {
  pin: string;
}