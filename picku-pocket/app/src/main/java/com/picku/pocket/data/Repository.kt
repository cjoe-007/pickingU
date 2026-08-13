package com.picku.pocket.data

class Repository(private val api: Api, val session: Session) {

    suspend fun login(username: String, password: String) {
        val r = api.login(LoginRequest(username, password))
        session.saveSession(r.accessToken, r.usuario.username, r.usuario.nombreCompleto)
    }

    fun logout() = session.clear()

    suspend fun lineasAsignadas(): List<LineaAsignada> = api.lineasAsignadas()

    suspend fun picking(lineaId: Long): List<PickingItem> = api.picking(lineaId)

    suspend fun pick(req: PickRequest): PickResultado = api.pick(req)

    suspend fun notificaciones(): List<Notificacion> = api.notificaciones(true)

    suspend fun marcarLeida(id: Long) {
        api.marcarLeida(id)
    }
}
