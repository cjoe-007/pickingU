package com.picku.pocket.data

// ----- Autenticación -----
data class LoginRequest(val username: String, val password: String)

data class UsuarioDto(
    val id: Long,
    val username: String,
    val nombreCompleto: String,
    val empresaId: Long?,          // null para SUPER_ADMIN
    val empresaNombre: String?,
    val perfiles: List<String>,
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresInMs: Long,
    val usuario: UsuarioDto,
)

// ----- Escaneo de línea -----
data class LineaScanRequest(val codigo: String)

data class LineaScan(
    val lineaId: Long,
    val numero: Int,
    val tipo: String,
    val codigoBarras: String,
    val sedeId: Long,
    val sedeNombre: String,
    val empresaNombre: String,
)

// ----- Escaneo de factura + wizard -----
data class FacturaScanRequest(val lineaCodigo: String, val numeroFactura: String)

data class WizardItem(
    val pedidoDetalleId: Long,
    val productoId: Long,
    val codigoBarras: String,
    val nombre: String,
    val cantidad: Int,
    val cantidadPickeada: Int,
    val estado: String,
    val posicionNumero: Int?,
    val pickeable: Boolean = true,
)

data class WizardResponse(
    val pedidoId: Long,
    val numeroFactura: String,
    val cliente: String?,
    val estado: String,
    val cajaNombre: String?,
    val noMatriculados: Int,
    val items: List<WizardItem>,
)

// ----- Pick / faltante -----
data class PickRequest(val pedidoId: Long, val codigoBarras: String)

data class FaltanteRequest(val pedidoDetalleId: Long, val cantidadEncontrada: Int? = null)

data class DeshacerRequest(val pedidoDetalleId: Long)

data class PickResultado(
    val pedidoDetalleId: Long,
    val codigoBarras: String,
    val cantidad: Int,
    val cantidadPickeada: Int,
    val detalleEstado: String,
    val pedidoEstado: String,
)
