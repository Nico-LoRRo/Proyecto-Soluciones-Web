import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Categoria, CategoriaDTO } from '../models/categoria.model';

@Injectable({
  providedIn: 'root'
})
export class CategoriaService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/categorias`;

  // 1. Listar todas las categorías (panel administrativo de la carta)
  listarTodas(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(this.api);
  }

  // 2. Listar solo categorías activas (para carta digital QR y filtros de comandas)
  listarActivas(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(`${this.api}/activas`);
  }

  // 3. Obtener una categoría puntual por ID
  obtenerPorId(id: number): Observable<Categoria> {
    return this.http.get<Categoria>(`${this.api}/${id}`);
  }

  // 4. Crear nueva categoría de tragos/comidas (solo Administrador)
  crear(dto: CategoriaDTO): Observable<Categoria> {
    return this.http.post<Categoria>(this.api, dto);
  }

  // 5. Actualizar nombre o descripción de categoría (solo Administrador)
  actualizar(id: number, dto: CategoriaDTO): Observable<Categoria> {
    return this.http.put<Categoria>(`${this.api}/${id}`, dto);
  }

  // 6. Activar o desactivar categoría (borrado lógico, solo Administrador)
  cambiarEstado(id: number, activo: boolean): Observable<void> {
    const params = new HttpParams().set('activo', activo.toString());
    return this.http.patch<void>(`${this.api}/${id}/estado`, null, { params });
  }
}
