import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  EmpaquePedido, Faltante, GavetaProducto, ImportacionResultado, Linea, Ola, Pedido,
  Productividad, Producto, ReporteEstado, UsuarioResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {

  private base = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // ----- Pedidos / Productos -----
  pedidos(opts: { sinOla?: boolean; olaId?: number } = {}): Observable<Pedido[]> {
    let params = new HttpParams();
    if (opts.sinOla) { params = params.set('sinOla', 'true'); }
    if (opts.olaId != null) { params = params.set('olaId', String(opts.olaId)); }
    return this.http.get<Pedido[]>(`${this.base}/pedidos`, { params });
  }

  productos(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.base}/productos`);
  }

  importar(file: File): Observable<ImportacionResultado> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ImportacionResultado>(`${this.base}/importaciones`, fd);
  }

  // ----- Olas -----
  olas(): Observable<Ola[]> {
    return this.http.get<Ola[]>(`${this.base}/olas`);
  }

  ola(id: number): Observable<Ola> {
    return this.http.get<Ola>(`${this.base}/olas/${id}`);
  }

  crearOla(codigo: string, metodo: string): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas`, { codigo, metodo });
  }

  asignarPedidos(id: number, pedidoIds: number[]): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas/${id}/pedidos`, { pedidoIds });
  }

  crearLinea(id: number, body: { numero: number; tipo: string; lineaOrigenId: number | null }): Observable<Linea> {
    return this.http.post<Linea>(`${this.base}/olas/${id}/lineas`, body);
  }

  matricular(id: number, lineaSacadoId: number,
             asignaciones: { numeroPosicion: number; pedidoId: number }[]): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas/${id}/matricula`, { lineaSacadoId, asignaciones });
  }

  liberar(id: number): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas/${id}/liberar`, {});
  }

  asignarPesador(olaId: number, lineaId: number, pesadorId: number): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas/${olaId}/lineas/${lineaId}/pesador`, { pesadorId });
  }

  // ----- Usuarios -----
  usuarios(perfil?: string): Observable<UsuarioResponse[]> {
    let params = new HttpParams();
    if (perfil) { params = params.set('perfil', perfil); }
    return this.http.get<UsuarioResponse[]>(`${this.base}/usuarios`, { params });
  }

  // ----- Capacidad de gaveta -----
  gavetas(pedidoId: number): Observable<GavetaProducto[]> {
    return this.http.get<GavetaProducto[]>(`${this.base}/pedidos/${pedidoId}/gavetas`);
  }

  // ----- Reportes -----
  reporteEstados(olaId?: number): Observable<ReporteEstado[]> {
    let params = new HttpParams();
    if (olaId != null) { params = params.set('olaId', String(olaId)); }
    return this.http.get<ReporteEstado[]>(`${this.base}/reportes/estados`, { params });
  }

  reporteFaltantes(olaId?: number): Observable<Faltante[]> {
    let params = new HttpParams();
    if (olaId != null) { params = params.set('olaId', String(olaId)); }
    return this.http.get<Faltante[]>(`${this.base}/reportes/faltantes`, { params });
  }

  reporteProductividad(): Observable<Productividad[]> {
    return this.http.get<Productividad[]>(`${this.base}/reportes/productividad`);
  }

  reporteExcel(olaId?: number): Observable<Blob> {
    let params = new HttpParams();
    if (olaId != null) { params = params.set('olaId', String(olaId)); }
    return this.http.get(`${this.base}/reportes/excel`, { params, responseType: 'blob' });
  }

  // ----- Empaque -----
  empaquePendientes(): Observable<EmpaquePedido[]> {
    return this.http.get<EmpaquePedido[]>(`${this.base}/empaque/pendientes`);
  }

  empaqueCerrar(pedidoId: number, pesoKg: number | null, bultos: number | null): Observable<void> {
    return this.http.post<void>(`${this.base}/empaque/${pedidoId}/cerrar`, { pesoKg, bultos });
  }

  packingListPdf(pedidoId: number): Observable<Blob> {
    return this.http.get(`${this.base}/empaque/${pedidoId}/packing-list.pdf`, { responseType: 'blob' });
  }
}
