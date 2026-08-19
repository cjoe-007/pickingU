package com.picku.pocket.data

class Repository(private val api: Api, val session: Session) {

    suspend fun login(username: String, password: String) {
        val r = api.login(LoginRequest(username, password))
        session.saveSession(r.accessToken, r.usuario.username, r.usuario.nombreCompleto, r.usuario.empresaNombre)
    }

    fun logout() = session.clear()

    suspend fun pedidos(): List<PickeadorPedido> = api.pedidos()

    suspend fun items(pedidoId: Long): List<WizardItem> = api.items(pedidoId)

    suspend fun pick(pedidoDetalleId: Long, codigoBarras: String): PickResultado =
        api.pick(PickRequest(pedidoDetalleId, codigoBarras))

    suspend fun faltante(pedidoDetalleId: Long, cantidadEncontrada: Double?): PickResultado =
        api.faltante(FaltanteRequest(pedidoDetalleId, cantidadEncontrada))
}
