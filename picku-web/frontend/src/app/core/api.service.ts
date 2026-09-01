import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Auditoria, Empresa, EmpresaCreateBody, Incompleto, ImportResultado, Linea, LineaScan, Matricula,
  Ola, OlaDetail, Pedido, PedidoDetail, PesajePendiente, PesajeResultado, PickResultado, Posicion,
  Producto, ProductoBody, Sede, SedeBody, UsuarioResponse, WizardResponse,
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

  // ===== Empresas (SUPER_ADMIN) =====
  empresas(): Observable<Empresa[]> { return this.http.get<Empresa[]>(`${this.base}/empresas`); }
  crearEmpresa(body: EmpresaCreateBody): Observable<Empresa> { return this.http.post<Empresa>(`${this.base}/empresas`, body); }
  activarEmpresa(id: number): Observable<Empresa> { return this.http.post<Empresa>(`${this.base}/empresas/${id}/activar`, {}); }
  desactivarEmpresa(id: number): Observable<Empresa> { return this.http.post<Empresa>(`${this.base}/empresas/${id}/desactivar`, {}); }

  // ===== Sedes (por empresa) =====
  sedes(): Observable<Sede[]> { return this.http.get<Sede[]>(`${this.base}/sedes`); }
  crearSede(body: SedeBody): Observable<Sede> { return this.http.post<Sede>(`${this.base}/sedes`, body); }
  actualizarSede(id: number, body: SedeBody): Observable<Sede> { return this.http.put<Sede>(`${this.base}/sedes/${id}`, body); }

  // ===== Config: Productos y cajas (por empresa) =====
  productos(tipo?: string): Observable<Producto[]> {
    let params = new HttpParams();
    if (tipo) { params = params.set('tipo', tipo); }
    return this.http.get<Producto[]>(`${this.base}/config/productos`, { params });
  }
  crearProducto(body: ProductoBody): Observable<Producto> { return this.http.post<Producto>(`${this.base}/config/productos`, body); }
  actualizarProducto(id: number, body: ProductoBody): Observable<Producto> { return this.http.put<Producto>(`${this.base}/config/productos/${id}`, body); }
  eliminarProducto(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/productos/${id}`); }
  importarProductos(file: File): Observable<ImportResultado> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ImportResultado>(`${this.base}/config/productos/importar`, fd);
  }

  // ===== Config: Líneas (por sede; base + espejos) =====
  lineas(): Observable<Linea[]> { return this.http.get<Linea[]>(`${this.base}/config/lineas`); }
  generarLineas(cantidad: number): Observable<Linea[]> { return this.http.post<Linea[]>(`${this.base}/config/lineas/generar`, { cantidad }); }
  lineaCodigos(): Observable<string[]> { return this.http.get<string[]>(`${this.base}/config/lineas/codigos`); }
  lineaCodigosPdf(): Observable<Blob> { return this.http.get(`${this.base}/config/lineas/codigos.pdf`, { responseType: 'blob' }); }

  // ===== Config: Posiciones (línea base de la sede) =====
  posiciones(): Observable<Posicion[]> { return this.http.get<Posicion[]>(`${this.base}/config/posiciones`); }
  generarPosiciones(cantidad: number): Observable<Posicion[]> { return this.http.post<Posicion[]>(`${this.base}/config/posiciones/generar`, { cantidad }); }

  // ===== Config: Matrículas (línea base de la sede) =====
  matriculas(): Observable<Matricula[]> { return this.http.get<Matricula[]>(`${this.base}/config/matriculas`); }
  asignarMatricula(posicionId: number, productoId: number): Observable<Matricula> {
    return this.http.post<Matricula>(`${this.base}/config/matriculas`, { posicionId, productoId });
  }
  eliminarMatricula(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/config/matriculas/${id}`); }

  // ===== Olas (por sede) =====
  olas(): Observable<Ola[]> { return this.http.get<Ola[]>(`${this.base}/olas`); }
  crearOla(codigo?: string): Observable<Ola> { return this.http.post<Ola>(`${this.base}/olas`, { codigo: codigo ?? null }); }
  ola(id: number): Observable<OlaDetail> { return this.http.get<OlaDetail>(`${this.base}/olas/${id}`); }
  cerrarOla(id: number): Observable<Ola> { return this.http.post<Ola>(`${this.base}/olas/${id}/cerrar`, {}); }
  reabrirOla(id: number, password: string, pedidoIds: number[]): Observable<Ola> {
    return this.http.post<Ola>(`${this.base}/olas/${id}/reabrir`, { password, pedidoIds });
  }
  importarFacturas(olaId: number, file: File): Observable<ImportResultado> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<ImportResultado>(`${this.base}/olas/${olaId}/importar`, fd);
  }
  olaFacturasPdf(id: number, cantidad?: number): Observable<Blob> {
    let params = new HttpParams();
    if (cantidad != null) { params = params.set('cantidad', String(cantidad)); }
    return this.http.get(`${this.base}/olas/${id}/facturas.pdf`, { params, responseType: 'blob' });
  }

  // ===== Pedidos (por sede) =====
  pedidos(olaId?: number): Observable<Pedido[]> {
    let params = new HttpParams();
    if (olaId != null) { params = params.set('olaId', String(olaId)); }
    return this.http.get<Pedido[]>(`${this.base}/pedidos`, { params });
  }
  pedido(id: number): Observable<PedidoDetail> { return this.http.get<PedidoDetail>(`${this.base}/pedidos/${id}`); }
  eliminarPedido(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/pedidos/${id}`); }
  pickingListPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/pedidos/${id}/picking-list`, { responseType: 'blob' });
  }

  // ===== Picking por escaneo =====
  escanearLinea(codigo: string): Observable<LineaScan> {
    return this.http.post<LineaScan>(`${this.base}/pickeador/linea`, { codigo });
  }
  escanearFactura(lineaCodigo: string, numeroFactura: string): Observable<WizardResponse> {
    return this.http.post<WizardResponse>(`${this.base}/pickeador/factura`, { lineaCodigo, numeroFactura });
  }
  pickItems(pedidoId: number): Observable<WizardResponse> {
    return this.http.get<WizardResponse>(`${this.base}/pickeador/pedido/${pedidoId}`);
  }
  pick(pedidoId: number, codigoBarras: string): Observable<PickResultado> {
    return this.http.post<PickResultado>(`${this.base}/pickeador/pick`, { pedidoId, codigoBarras });
  }
  faltante(pedidoDetalleId: number, cantidadEncontrada?: number | null): Observable<PickResultado> {
    return this.http.post<PickResultado>(`${this.base}/pickeador/faltante`,
      { pedidoDetalleId, cantidadEncontrada: cantidadEncontrada ?? null });
  }
  deshacerPick(pedidoDetalleId: number): Observable<PickResultado> {
    return this.http.post<PickResultado>(`${this.base}/pickeador/deshacer`, { pedidoDetalleId });
  }

  // ===== Pesaje (por sede) =====
  pesajePendientes(): Observable<PesajePendiente[]> { return this.http.get<PesajePendiente[]>(`${this.base}/pesaje/pendientes`); }
  pesajeIncompletos(): Observable<Incompleto[]> { return this.http.get<Incompleto[]>(`${this.base}/pesaje/incompletos`); }
  pesar(pedidoId: number, pesoRealGr: number): Observable<PesajeResultado> {
    return this.http.post<PesajeResultado>(`${this.base}/pesaje`, { pedidoId, pesoRealGr });
  }

  // ===== Auditoría (por empresa) =====
  auditoria(accion?: string): Observable<Auditoria[]> {
    let params = new HttpParams();
    if (accion) { params = params.set('accion', accion); }
    return this.http.get<Auditoria[]>(`${this.base}/auditoria`, { params });
  }
}
