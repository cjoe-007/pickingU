package com.picku.pocket

import android.content.Context
import com.picku.pocket.data.ApiClient
import com.picku.pocket.data.Repository
import com.picku.pocket.data.Session

/** Inyección de dependencias mínima (sin framework), inicializada en PickuApp. */
object ServiceLocator {

    lateinit var session: Session
        private set
    lateinit var repository: Repository
        private set

    fun init(context: Context) {
        session = Session(context.applicationContext)
        repository = Repository(ApiClient.create(session), session)
    }
}
