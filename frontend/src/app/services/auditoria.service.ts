import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Anulacion } from '../models/anulacion.model';
import { HistorialAcceso } from '../models/historial-acceso.model';

@Injectable({
  providedIn: 'root'
})
export class AuditoriaService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/auditoria`;

  // 1. Listar bitácora completa de accesos (IP, método PASSWORD/PIN, fecha y resultado)
  listarTodos(): Observable<HistorialAcceso[]> {
    return this.http.get<HistorialAcceso[]>(this.api);
  }

  // 2. Filtrar historial de accesos de un empleado puntual por su ID
  listarPorUsuario(usuarioId: number): Observable<HistorialAcceso[]> {
    return this.http.get<HistorialAcceso[]>(`${this.api}/usuario/${usuarioId}`);
  }

  // 4. Bitácora de anulaciones (motivo, monto, quién pidió y quién autorizó)
  listarAnulaciones(): Observable<Anulacion[]> {
    return this.http.get<Anulacion[]>(`${this.api}/anulaciones`);
  }

  // 3. Filtrar accesos por rango de fechas (formato ISO)
  listarPorRangoFecha(inicio: string, fin: string): Observable<HistorialAcceso[]> {
    const params = new HttpParams()
      .set('inicio', inicio)
      .set('fin', fin);
    return this.http.get<HistorialAcceso[]>(`${this.api}/rango`, { params });
  }
}
