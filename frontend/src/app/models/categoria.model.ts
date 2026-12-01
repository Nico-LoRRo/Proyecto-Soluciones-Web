export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string;
  activo: boolean;
  // Estación de preparación en el KDS
  estacion?: Estacion;
}

export type Estacion = 'BARRA' | 'COCINA' | string;

export interface CategoriaDTO {
  id?: number;
  nombre: string;
  descripcion?: string;
  activo?: boolean;
  estacion?: Estacion;
}