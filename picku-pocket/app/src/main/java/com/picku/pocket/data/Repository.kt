package com.picku.pocket.data

class Repository(private val api: Api, val session: Session) {

    /** Sostiene la línea escaneada durante el flujo de picking. */
    var lineaActual: LineaScan? = null

    suspend fun login(username: String, password: String) {
        val r = api.login(LoginRequest(username, password))
        session.saveSession(
            r.accessToken, r.usuario.username, r.usuario.nombreCompleto,
            r.usuario.empresaNombre, r.usuario.perfiles,
        )
    }

    fun logout() {
        lineaActual = null
        session.clear()
    }

    suspend fun escanearLinea(codigo: String): LineaScan {
        val l = api.escanearLinea(LineaScanRequest(codigo))
        lineaActual = l
        return l
    }

    suspend fun escanearFactura(numeroFactura: String): WizardResponse {
        val linea = lineaActual ?: throw IllegalStateException("Escanea primero la línea.")
        return api.escanearFactura(FacturaScanRequest(linea.codigoBarras, numeroFactura))
    }

    suspend fun items(pedidoId: Long): WizardResponse = api.items(pedidoId)

    suspend fun pick(pedidoId: Long, codigoBarras: String): PickResultado =
        api.pick(PickRequest(pedidoId, codigoBarras))

    suspend fun faltante(pedidoDetalleId: Long, cantidadEncontrada: Int?): PickResultado =
        api.faltante(FaltanteRequest(pedidoDetalleId, cantidadEncontrada))

    suspend fun deshacer(pedidoDetalleId: Long): PickResultado =
        api.deshacer(DeshacerRequest(pedidoDetalleId))
}
