export interface UsuarioResponse {
  id: number;
  username: string;
  nombreCompleto: string;
  activo: boolean;
  temaPref: string;
  empresaId: number;
  empresaNombre: string;
  perfiles: string[];
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  usuario: UsuarioResponse;
}

export interface Empresa {
  id: number;
  nombre: string;
  activo: boolean;
  sedes: number;
}

export interface EmpresaCreateBody {
  nombre: string;
  adminUsername: string;
  adminPassword: string;
  adminNombre: string;
  sedeInicial?: string | null;
}

export interface Sede {
  id: number;
  empresaId: number;
  nombre: string;
  activo: boolean;
}

export interface SedeBody {
  nombre: string;
  activo: boolean;
}

// Perfiles asignables dentro de una empresa (SUPER_ADMIN no es asignable).
export const ROLES = ['ADMIN', 'MATRICULADOR', 'PICKEADOR', 'PESADOR'];

// ----- Configuración (v3) -----
export type TipoProducto = 'PRODUCTO' | 'EMPAQUE';

export interface Linea {
  id: number;
  numero: number;
  tipo: 'BASE' | 'ESPEJO';
  esBase: boolean;
  lineaBaseId: number | null;
  codigoBarras: string;
  activo: boolean;
  totalPosiciones: number;
}

export interface Posicion {
  id: number;
  lineaId: number;
  numero: number;
}

export interface Producto {
  id: number;
  codigoBarras: string;
  nombre: string;
  tipo: TipoProducto;
  pesoGr: number | null;
  altoCm: number | null;
  anchoCm: number | null;
  largoCm: number | null;
  volumenCm3: number | null;
  activo: boolean;
  pickeable: boolean;
}

export interface ProductoBody {
  codigoBarras: string;
  nombre: string;
  tipo: TipoProducto;
  pesoGr: number | null;
  altoCm: number | null;
  anchoCm: number | null;
  largoCm: number | null;
  pickeable: boolean;
}

export interface Matricula {
  id: number;
  posicionId: number;
  numeroPosicion: number;
  productoId: number;
  productoNombre: string;
  productoCodigoBarras: string;
}

export interface ImportResultado {
  importados: number;
  actualizados: number;
  errores: number;
  mensajes: string[];
}

// ----- Olas y pedidos (v3) -----
export interface Ola {
  id: number;
  codigo: string;
  estado: 'ABIERTA' | 'CERRADA';
  creadoEn: string | null;
  cerradoEn: string | null;
  totalPedidos: number;
}

export interface Pedido {
  id: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  items: number;
  volumenTotalCm3: number | null;
  cajaId: number | null;
  cajaNombre: string | null;
}

export interface OlaDetail {
  id: number;
  codigo: string;
  estado: 'ABIERTA' | 'CERRADA';
  pedidos: Pedido[];
}

export interface PedidoDetalle {
  productoId: number;
  codigoBarras: string;
  nombre: string;
  cantidad: number;
  cantidadPickeada: number;
  estado: string;
  posicionNumero: number | null;
}

export interface PedidoDetail {
  id: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  olaCodigo: string;
  volumenTotalCm3: number | null;
  cajaId: number | null;
  cajaNombre: string | null;
  detalles: PedidoDetalle[];
}

// ----- Picking por escaneo (v3) -----
export interface LineaScan {
  lineaId: number;
  numero: number;
  tipo: string;
  codigoBarras: string;
  sedeId: number;
  sedeNombre: string;
  empresaNombre: string;
}

export interface WizardItem {
  pedidoDetalleId: number;
  productoId: number;
  codigoBarras: string;
  nombre: string;
  cantidad: number;
  cantidadPickeada: number;
  estado: string;
  posicionNumero: number | null;
  pickeable: boolean;
}

export interface WizardResponse {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  cajaNombre: string | null;
  noMatriculados: number;
  items: WizardItem[];
}

export interface PickResultado {
  pedidoDetalleId: number;
  codigoBarras: string;
  cantidad: number;
  cantidadPickeada: number;
  detalleEstado: string;
  pedidoEstado: string;
}

// ----- Pesaje (v3) -----
export interface PesajePendiente {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  cajaNombre: string | null;
  pesoCajaGr: number | null;
  pesoEsperadoGr: number;
}

export interface PesajeResultado {
  pedidoId: number;
  pesoEsperadoGr: number;
  pesoRealGr: number;
  diferenciaGr: number;
  resultado: string;
}

export interface IncompletoFaltante {
  codigoBarras: string;
  nombre: string;
  cantidadSolicitada: number;
  cantidadPickeada: number;
  cantidadFaltante: number;
}

export interface Incompleto {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  pickeadorNombre: string | null;
  faltantes: IncompletoFaltante[];
}

// ----- Auditoría (v3) -----
export interface Auditoria {
  id: number;
  fecha: string | null;
  sedeId: number | null;
  lineaId: number | null;
  usuario: string | null;
  rol: string | null;
  numeroFactura: string | null;
  accion: string;
  estadoAnterior: string | null;
  estadoNuevo: string | null;
  pickeador: string | null;
  pesador: string | null;
  faltantes: string | null;
  peso: number | null;
  resultado: string | null;
}
