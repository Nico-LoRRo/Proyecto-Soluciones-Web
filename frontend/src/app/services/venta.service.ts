import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Venta, CobrarVentaRequest, AnularVentaRequest } from '../models/venta.model';
import { Pedido } from '../models/pedido.model';

@Injectable({
  providedIn: 'root'
})
export class VentaService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/ventas`;

  // 1. Listar todas las ventas emitidas
  listarTodas(): Observable<Venta[]> {
    return this.http.get<Venta[]>(this.api);
  }

  // 2. Obtener comprobante de venta puntual por ID
  obtenerPorId(id: number): Observable<Venta> {
    return this.http.get<Venta>(`${this.api}/${id}`);
  }

  // 3. Generar pre-cuenta por mesa (coloca la mesa en color ámbar PIDIENDO_CUENTA)
  obtenerPreCuentaPorMesa(mesaId: number): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/mesa/${mesaId}/pre-cuenta`, {});
  }

  // 4. Cobrar cuenta (mesa o venta rápida): valida montos, calcula vuelto, acumula en caja y emite comprobante
  cobrarCuenta(req: CobrarVentaRequest): Observable<Venta> {
    return this.http.post<Venta>(`${this.api}/cobrar`, req);
  }

  // 5. Anular un comprobante del turno abierto (PIN de Administrador y motivo obligatorios)
  anularVenta(id: number, req: AnularVentaRequest): Observable<Venta> {
    return this.http.post<Venta>(`${this.api}/${id}/anular`, req);
  }
}
