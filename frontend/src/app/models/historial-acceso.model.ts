import { Usuario } from './usuario.model';

export interface HistorialAcceso {
  id: number;
  usuario: Usuario;
  fechaHora: string;
  metodoIngreso: 'PASSWORD' | 'PIN' | string;
  exitoso: boolean;
  ipTerminal?: string;
}