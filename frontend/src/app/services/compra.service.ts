import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Compra, RegistrarCompraRequest } from '../models/compra.model';
import { Merma, RegistrarMermaRequest } from '../models/merma.model';

@Injectable({
  providedIn: 'root'
})
export class CompraService {
  private http = inject(HttpClient);
  private api = `${environment.apiUrl}/v1/compras`;

  // 1. Listar facturas de compra de mercadería
  listarCompras(): Observable<Compra[]> {
    return this.http.get<Compra[]>(this.api);
  }

  // 2. Obtener detalle de factura de compra por ID
  obtenerCompraPorId(id: number): Observable<Compra> {
    return this.http.get<Compra>(`${this.api}/${id}`);
  }

  // 3. Registrar compra de mercadería (incrementa stock y actualiza costos referenciales)
  registrarCompra(req: RegistrarCompraRequest): Observable<Compra> {
    return this.http.post<Compra>(this.api, req);
  }

  // 4. Listar historial de roturas y mermas registradas
  listarMermas(): Observable<Merma[]> {
    return this.http.get<Merma[]>(`${this.api}/mermas`);
  }

  // 5. Registrar merma de producto (baja autorizada de stock por rotura o vencimiento)
  registrarMerma(req: RegistrarMermaRequest): Observable<Merma> {
    return this.http.post<Merma>(`${this.api}/mermas`, req);
  }
}
