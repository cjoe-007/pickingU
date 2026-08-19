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
}

export const ROLES = ['ADMIN', 'MATRICULADOR', 'PICKEADOR', 'PESADOR'];

// ----- Configuración -----
export interface Linea {
  id: number;
  numero: number;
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
  pesoGr: number | null;
  altoCm: number | null;
  anchoCm: number | null;
  largoCm: number | null;
  volumenCm3: number | null;
  activo: boolean;
}

export interface Matricula {
  id: number;
  posicionId: number;
  numeroPosicion: number;
  lineaId: number;
  lineaNumero: number;
  productoId: number;
  productoNombre: string;
  codigoBarras: string;
}

export interface Caja {
  id: number;
  nombre: string;
  largoCm: number;
  anchoCm: number;
  altoCm: number;
  volumenCm3: number;
  activo: boolean;
}

export interface ImportResultado {
  importados: number;
  actualizados: number;
  errores: number;
  mensajes: string[];
}

export interface ProductoBody {
  codigoBarras: string;
  nombre: string;
  pesoGr: number | null;
  altoCm: number | null;
  anchoCm: number | null;
  largoCm: number | null;
}

export interface CajaBody {
  nombre: string;
  largoCm: number | null;
  anchoCm: number | null;
  altoCm: number | null;
}

// ----- Pedidos -----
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

export interface PedidoDetalle {
  productoId: number;
  codigoBarras: string;
  nombre: string;
  cantidad: number;
  volumenUnitCm3: number | null;
  subtotalCm3: number | null;
  estado: string;
}

export interface PedidoDetail {
  id: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  volumenTotalCm3: number | null;
  cajaId: number | null;
  cajaNombre: string | null;
  detalles: PedidoDetalle[];
}

// ----- Olas / asignación -----
export interface Ola {
  id: number;
  codigo: string;
  estado: string;
  margenDesequilibrio: number;
  totalPickeadores: number;
  totalAsignados: number;
}

export interface CargaPickeador {
  pickeadorId: number;
  nombre: string;
  pedidos: number;
  unidades: number;
}

export interface AsignacionItem {
  id: number | null;
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  unidades: number;
  pickeadorId: number;
  pickeadorNombre: string;
}

export interface OlaDetail {
  id: number;
  codigo: string;
  estado: string;
  margenDesequilibrio: number;
  cargas: CargaPickeador[];
  asignaciones: AsignacionItem[];
}

export interface PendientePedido {
  id: number;
  numeroFactura: string;
  cliente: string | null;
  items: number;
  unidades: number;
  cajaNombre: string | null;
}

export interface AsignacionResultado {
  asignacion: AsignacionItem;
  alerta: string | null;
  sugeridos: CargaPickeador[];
  cargas: CargaPickeador[];
}

// ----- Pesaje -----
export interface PesajePendiente {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  cajaNombre: string | null;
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
  cantidadEncontrada: number;
  cantidadFaltante: number;
}

export interface Incompleto {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  pickeadorNombre: string | null;
  faltantes: IncompletoFaltante[];
}

// ----- Pickeador (web) -----
export interface PickeadorPedido {
  pedidoId: number;
  numeroFactura: string;
  cliente: string | null;
  estado: string;
  items: number;
  pendientes: number;
  cajaNombre: string | null;
}

export interface WizardItem {
  pedidoDetalleId: number;
  codigoBarras: string;
  nombre: string;
  cantidad: number;
  cantidadPickeada: number;
  estado: string;
  lineaNumero: number | null;
  posicionNumero: number | null;
}

export interface PickResultado {
  pedidoDetalleId: number;
  estadoProducto: string;
  pedidoEstado: string;
}

// ----- Auditoría -----
export interface Auditoria {
  id: number;
  fecha: string;
  usuario: string | null;
  rol: string | null;
  pedidoId: number | null;
  accion: string;
  estadoAnterior: string | null;
  estadoNuevo: string | null;
  faltantes: string | null;
  peso: number | null;
  resultadoValidacion: string | null;
}
