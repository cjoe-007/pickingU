package com.picku.pocket.notif

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.picku.pocket.ServiceLocator

/**
 * Consulta periódicamente las notificaciones no leídas y muestra una
 * notificación local por cada una nueva. (Capa "polling"; el push real con
 * FCM se agrega después detrás de la misma idea.)
 */
class NotificationWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val session = ServiceLocator.session
        val repo = ServiceLocator.repository
        if (!session.isLoggedIn) return Result.success()

        return try {
            val notifs = repo.notificaciones()
            notifs.filter { it.id > session.lastNotifId }
                .sortedBy { it.id }
                .forEach { n -> Notifications.show(applicationContext, n.id.toInt(), n.titulo, n.mensaje) }

            val maxId = notifs.maxOfOrNull { it.id } ?: session.lastNotifId
            if (maxId > session.lastNotifId) session.lastNotifId = maxId
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
