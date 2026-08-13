package com.picku.pocket

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.picku.pocket.notif.NotificationWorker
import com.picku.pocket.notif.Notifications
import java.util.concurrent.TimeUnit

class PickuApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        Notifications.createChannel(this)
        programarPolling()
    }

    private fun programarPolling() {
        val request = PeriodicWorkRequestBuilder<NotificationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "picku-notif-poll",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
