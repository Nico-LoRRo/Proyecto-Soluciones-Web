export interface Proveedor {
  id: number;
  rucDni: string;
  razonSocial: string;
  telefono?: string;
  email?: string;
  direccion?: string;
  contactoNombre?: string;
}

export interface ProveedorDTO {
  id?: number;
  rucDni: string;
  razonSocial: string;
  telefono?: string;
  email?: string;
  direccion?: string;
  contactoNombre?: string;
}
