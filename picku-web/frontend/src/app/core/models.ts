export interface UsuarioResponse {
  id: number;
  username: string;
  nombreCompleto: string;
  temaPref: string;
  perfiles: string[];
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  usuario: UsuarioResponse;
}

export interface Pedido {
  id: number;
  numeroOrden: string;
  cliente: string | null;
  estado: string;
  items: number;
  olaId: number | null;
  olaCodigo: string | null;
}

export interface ImportacionResultado {
  importacionId: number;
  totalRegistros: number;
  totalOk: number;
  totalError: number;
  estado: string;
  errores: string[];
}

export interface Posicion {
  numeroPosicion: number;
  pedidoId: number;
  numeroOrden: string;
}

export interface Linea {
  id: number;
  numero: number;
  tipo: string;
  lineaOrigenId: number | null;
  estado: string;
  posiciones: Posicion[];
}

export interface Ola {
  id: number;
  codigo: string;
  metodo: string;
  estado: string;
  lineas: Linea[];
}

export interface Producto {
  id: number;
  sku: string;
  codigoBarras: string;
  descripcion: string;
  unidadMedida: string;
}

export interface GavetaProducto {
  productoId: number;
  sku: string;
  descripcion: string;
  cantidad: number;
  unidadesPorGaveta: number | null;
  gavetasNecesarias: number | null;
}

export interface ReporteEstado {
  estado: string;
  cantidad: number;
}

export interface Faltante {
  numeroOrden: string;
  sku: string;
  descripcion: string;
  cantidadSolicitada: number;
  cantidadPickeada: number;
}

export interface Productividad {
  pesador: string;
  movimientos: number;
  unidades: number;
}

export interface EmpaquePedido {
  id: number;
  numeroOrden: string;
  cliente: string | null;
  estado: string;
  items: number;
}
