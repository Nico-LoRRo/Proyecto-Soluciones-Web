import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Rol } from '../models/rol.model';

@Injectable({
  providedIn: 'root'
})
export class RolService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/roles`;

  // 1. Listar todos los roles de seguridad oficiales
  listarTodos(): Observable<Rol[]> {
    return this.http.get<Rol[]>(this.api);
  }

  // 2. Obtener rol puntual por ID
  obtenerPorId(id: number): Observable<Rol> {
    return this.http.get<Rol>(`${this.api}/${id}`);
  }

  // 3. Crear nuevo rol
  crear(rol: Rol): Observable<Rol> {
    return this.http.post<Rol>(this.api, rol);
  }
}
