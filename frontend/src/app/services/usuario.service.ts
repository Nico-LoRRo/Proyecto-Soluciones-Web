import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Usuario, UsuarioDTO } from '../models/usuario.model';

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/usuarios`;

  // 1. Listar todo el personal del bar
  listarTodos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.api);
  }

  // 2. Listar empleados en estado activo
  listarActivos(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(`${this.api}/activos`);
  }

  // 3. Consultar datos de un empleado por ID
  obtenerPorId(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.api}/${id}`);
  }

  // 4. Registrar nuevo empleado con contraseña, rol y PIN táctil de 4 dígitos
  crear(dto: UsuarioDTO): Observable<Usuario> {
    return this.http.post<Usuario>(this.api, dto);
  }

  // 5. Actualizar información, rol o PIN del empleado
  actualizar(id: number, dto: UsuarioDTO): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.api}/${id}`, dto);
  }

  // 6. Activar o desactivar empleado (bloqueo inmediato en sistema)
  cambiarEstado(id: number, activo: boolean): Observable<void> {
    const params = new HttpParams().set('activo', activo.toString());
    return this.http.patch<void>(`${this.api}/${id}/estado`, null, { params });
  }
}
