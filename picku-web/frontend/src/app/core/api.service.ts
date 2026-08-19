import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AsignacionResultado, Auditoria, Caja, CajaBody, CargaPickeador, Empresa, Incompleto,
  ImportResultado, Linea, Matricula, Ola, OlaDetail, Pedido, PedidoDetail, PendientePedido,
  PesajePendiente, PesajeResultado, PickeadorPedido, PickResultado, Posicion, Producto,
  ProductoBody, UsuarioResponse, WizardItem,
} from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {

  private base = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // ===== Usuarios =====
  usuarios(perfil?: string): Observable<UsuarioResponse[]> {
    let params = new HttpParams();
    if (perfil) { params = params.set('perfil', perfil); }
    return this.http.get<UsuarioResponse[]>(`${this.base}/usuarios`, { params });
  }
  crearUsuario(body: { username: string; password: string; nombreCompleto: string; perfiles: string[] }): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>(`${this.base}/usuarios`, body);
  }
  actualizarUsuario(id: number, body: { nombreCompleto: string; perfiles: string[]; activo: boolean; password?: string | null }): Observable<UsuarioResponse> {
    return this.http.put<UsuarioResponse>(`${this.base}/usuarios/${id}`, body);
  }
  activarUsuario(id: number): Observable<void> { return this.http.post<void>(`${this.base}/usuarios/${id}/activar`, {}); }
  desactivarUsuario(id: number): Observable<void> { return this.http.post<void>(`${this.base}/usuarios/${id}/desactivar`, {}); }

  // ===== Empresas =====
  empresas(): Observable<Empresa[]> { return this.http.get<Empresa[]>(`${this.base}/empresas`); }
  crearEmpresa(nombre: string): Observable<Empresa> { return this.http.post<Empresa>(`${this.base}/empresas`, { nombre }); }

  // ===== Config: Líneas y Posiciones =====
  lineas(): Observable<Linea[]> { return this.http.get<Linea[]>(`${this.base}/config/lineas`); }
  crearLinea(numero: number): Observable<Linea> { return this.http.post<Linea>(`${this.base}/config/lineas`, { numero }); }
  generarLineas(hasta: number): Observable<Linea[]> { return this.http.post<Linea[]>(`${this.base}/config/lineas/generar`, { hasta }); }
  eliminarLinea(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/lineas/${id}`); }

  posiciones(lineaId: number): Observable<Posicion[]> { return this.http.get<Posicion[]>(`${this.base}/config/lineas/${lineaId}/posiciones`); }
  crearPosicion(lineaId: number, numero: number): Observable<Posicion> { return this.http.post<Posicion>(`${this.base}/config/lineas/${lineaId}/posiciones`, { numero }); }
  generarPosiciones(lineaId: number, hasta: number): Observable<Posicion[]> { return this.http.post<Posicion[]>(`${this.base}/config/lineas/${lineaId}/posiciones/generar`, { hasta }); }
  eliminarPosicion(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/lineas/posiciones/${id}`); }

  // ===== Config: Productos =====
  productos(): Observable<Producto[]> { return this.http.get<Producto[]>(`${this.base}/config/productos`); }
  crearProducto(body: ProductoBody): Observable<Producto> { return this.http.post<Producto>(`${this.base}/config/productos`, body); }
  actualizarProducto(id: number, body: ProductoBody): Observable<Producto> { return this.http.put<Producto>(`${this.base}/config/productos/${id}`, body); }
  eliminarProducto(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/productos/${id}`); }
  importarProductos(file: File): Observable<ImportResultado> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ImportResultado>(`${this.base}/config/productos/importar`, fd);
  }

  // ===== Config: Matrículas =====
  matriculas(lineaId: number): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(`${this.base}/config/matriculas`, { params: new HttpParams().set('lineaId', String(lineaId)) });
  }
  asignarMatricula(posicionId: number, productoId: number): Observable<Matricula> {
    return this.http.post<Matricula>(`${this.base}/config/matriculas`, { posicionId, productoId });
  }
  eliminarMatricula(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/matriculas/${id}`); }

  // ===== Config: Cajas =====
  cajas(): Observable<Caja[]> { return this.http.get<Caja[]>(`${this.base}/config/cajas`); }
  crearCaja(body: CajaBody): Observable<Caja> { return this.http.post<Caja>(`${this.base}/config/cajas`, body); }
  actualizarCaja(id: number, body: CajaBody): Observable<Caja> { return this.http.put<Caja>(`${this.base}/config/cajas/${id}`, body); }
  eliminarCaja(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/cajas/${id}`); }

  // ===== Pedidos =====
  pedidos(): Observable<Pedido[]> { return this.http.get<Pedido[]>(`${this.base}/pedidos`); }
  pedido(id: number): Observable<PedidoDetail> { return this.http.get<PedidoDetail>(`${this.base}/pedidos/${id}`); }
  importarPedidos(file: File): Observable<ImportResultado> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ImportResultado>(`${this.base}/pedidos/importar`, fd);
  }
  eliminarPedido(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/pedidos/${id}`); }

  // ===== Olas / asignación =====
  olas(): Observable<Ola[]> { return this.http.get<Ola[]>(`${this.base}/olas`); }
  crearOla(codigo: string, margenDesequilibrio: number | null): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas`, { codigo, margenDesequilibrio });
  }
  ola(id: number): Observable<OlaDetail> { return this.http.get<OlaDetail>(`${this.base}/olas/${id}`); }
  setPickeadores(id: number, pickeadorIds: number[]): Observable<OlaDetail> {
    return this.http.put<OlaDetail>(`${this.base}/olas/${id}/pickeadores`, { pickeadorIds });
  }
  pendientes(): Observable<PendientePedido[]> { return this.http.get<PendientePedido[]>(`${this.base}/olas/pendientes`); }
  asignarManual(id: number, pedidoId: number, pickeadorId: number): Observable<AsignacionResultado> {
    return this.http.post<AsignacionResultado>(`${this.base}/olas/${id}/asignar`, { pedidoId, pickeadorId });
  }
  asignarAutomatico(id: number): Observable<CargaPickeador[]> {
    return this.http.post<CargaPickeador[]>(`${this.base}/olas/${id}/asignar-automatico`, {});
  }
  desasignar(id: number, asignacionId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/olas/${id}/asignaciones/${asignacionId}`);
  }

  // ===== Pesaje =====
  pesajePendientes(): Observable<PesajePendiente[]> { return this.http.get<PesajePendiente[]>(`${this.base}/pesaje/pendientes`); }
  pesajeIncompletos(): Observable<Incompleto[]> { return this.http.get<Incompleto[]>(`${this.base}/pesaje/incompletos`); }
  pesar(pedidoId: number, pesoRealGr: number): Observable<PesajeResultado> {
    return this.http.post<PesajeResultado>(`${this.base}/pesaje`, { pedidoId, pesoRealGr });
  }

  // ===== Pickeador (web, para pruebas) =====
  miPickingPedidos(): Observable<PickeadorPedido[]> { return this.http.get<PickeadorPedido[]>(`${this.base}/pickeador/pedidos`); }
  miPickingItems(pedidoId: number): Observable<WizardItem[]> { return this.http.get<WizardItem[]>(`${this.base}/pickeador/pedidos/${pedidoId}/items`); }
  pickearItem(pedidoDetalleId: number, codigoBarras: string): Observable<PickResultado> {
    return this.http.post<PickResultado>(`${this.base}/pickeador/pick`, { pedidoDetalleId, codigoBarras });
  }
  faltanteItem(pedidoDetalleId: number, cantidadEncontrada: number | null): Observable<PickResultado> {
    return this.http.post<PickResultado>(`${this.base}/pickeador/faltante`, { pedidoDetalleId, cantidadEncontrada });
  }

  // ===== Auditoría =====
  auditoria(accion?: string, pedidoId?: number): Observable<Auditoria[]> {
    let params = new HttpParams();
    if (accion) { params = params.set('accion', accion); }
    if (pedidoId != null) { params = params.set('pedidoId', String(pedidoId)); }
    return this.http.get<Auditoria[]>(`${this.base}/auditoria`, { params });
  }
}
