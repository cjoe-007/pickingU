package com.picku.pocket.data

data class LoginRequest(val username: String, val password: String)

data class UsuarioDto(
    val id: Long,
    val username: String,
    val nombreCompleto: String,
    val temaPref: String?,
    val perfiles: List<String>,
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresInMs: Long,
    val usuario: UsuarioDto,
)

data class LineaAsignada(
    val id: Long,
    val numero: Int,
    val tipo: String,
    val olaId: Long,
    val olaCodigo: String,
    val estado: String,
    val totalOrdenes: Int,
)

data class PickingOrden(
    val pedidoDetalleId: Long,
    val numeroOrden: String,
    val numeroPosicion: Int,
    val cantidadSolicitada: Double,
    val cantidadPickeada: Double,
    val estado: String,
)

data class PickingItem(
    val productoId: Long,
    val sku: String,
    val codigoBarras: String?,
    val descripcion: String,
    val cantidadTotal: Double,
    val cantidadPendiente: Double,
    val ordenes: List<PickingOrden>,
)

data class PickRequest(
    val pedidoDetalleId: Long,
    val cantidad: Double,
    val pesoFisicoGr: Double? = null,
    val estado: String? = null,
)

data class PickResultado(
    val pedidoDetalleId: Long,
    val cantidadPickeada: Double,
    val estado: String,
    val resultadoPeso: String?,
)

data class Notificacion(
    val id: Long,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val referenciaId: Long?,
    val leida: Boolean,
    val creadoEn: String?,
)
