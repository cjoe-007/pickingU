package com.picku.pocket

import android.app.Application

class PickuApp : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
