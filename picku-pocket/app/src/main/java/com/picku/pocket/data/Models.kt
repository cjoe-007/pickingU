package com.picku.pocket.data

data class LoginRequest(val username: String, val password: String)

data class UsuarioDto(
    val id: Long,
    val username: String,
    val nombreCompleto: String,
    val empresaId: Long,
    val empresaNombre: String,
    val perfiles: List<String>,
)

data class LoginResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresInMs: Long,
    val usuario: UsuarioDto,
)

/** Un pedido asignado al pickeador. */
data class PickeadorPedido(
    val pedidoId: Long,
    val numeroFactura: String,
    val cliente: String?,
    val estado: String,
    val items: Int,
    val pendientes: Int,
    val cajaNombre: String?,
)

/** Un producto del recorrido (wizard). */
data class WizardItem(
    val pedidoDetalleId: Long,
    val codigoBarras: String,
    val nombre: String,
    val cantidad: Double,
    val cantidadPickeada: Double,
    val estado: String,
    val lineaNumero: Int?,
    val posicionNumero: Int?,
)

data class PickRequest(val pedidoDetalleId: Long, val codigoBarras: String)

data class FaltanteRequest(val pedidoDetalleId: Long, val cantidadEncontrada: Double? = null)

data class PickResultado(
    val pedidoDetalleId: Long,
    val estadoProducto: String,
    val pedidoEstado: String,
)
