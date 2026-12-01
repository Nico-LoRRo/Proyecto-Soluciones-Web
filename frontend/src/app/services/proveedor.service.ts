import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Proveedor, ProveedorDTO } from '../models/proveedor.model';

@Injectable({
  providedIn: 'root'
})
export class ProveedorService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/proveedores`;

  // 1. Listar todos los proveedores y distribuidores
  listarTodos(): Observable<Proveedor[]> {
    return this.http.get<Proveedor[]>(this.api);
  }

  // 2. Obtener proveedor por ID
  obtenerPorId(id: number): Observable<Proveedor> {
    return this.http.get<Proveedor>(`${this.api}/${id}`);
  }

  // 3. Buscar proveedor por RUC o DNI
  obtenerPorRuc(rucDni: string): Observable<Proveedor> {
    return this.http.get<Proveedor>(`${this.api}/ruc/${rucDni}`);
  }

  // 4. Crear nuevo proveedor
  crear(dto: ProveedorDTO): Observable<Proveedor> {
    return this.http.post<Proveedor>(this.api, dto);
  }

  // 5. Actualizar datos de proveedor
  actualizar(id: number, dto: ProveedorDTO): Observable<Proveedor> {
    return this.http.put<Proveedor>(`${this.api}/${id}`, dto);
  }

  // 6. Eliminar proveedor
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }
}
