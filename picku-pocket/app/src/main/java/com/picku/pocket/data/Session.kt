package com.picku.pocket.data

import android.content.Context

/** Persistencia simple de sesión y preferencias (SharedPreferences). */
class Session(context: Context) {

    private val prefs = context.getSharedPreferences("picku", Context.MODE_PRIVATE)

    val token: String? get() = prefs.getString("token", null)
    val nombre: String? get() = prefs.getString("nombre", null)
    val username: String? get() = prefs.getString("username", null)

    val isLoggedIn: Boolean get() = !token.isNullOrBlank()

    fun saveSession(token: String, username: String, nombre: String) {
        prefs.edit()
            .putString("token", token)
            .putString("username", username)
            .putString("nombre", nombre)
            .apply()
    }

    fun clear() {
        prefs.edit().remove("token").remove("username").remove("nombre").apply()
    }

    /** Tema: null = seguir el del sistema. */
    var darkTheme: Boolean?
        get() = if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null
        set(value) {
            if (value == null) prefs.edit().remove("dark").apply()
            else prefs.edit().putBoolean("dark", value).apply()
        }

    /** Última notificación por la que ya avisamos (para no repetir). */
    var lastNotifId: Long
        get() = prefs.getLong("lastNotifId", 0L)
        set(value) = prefs.edit().putLong("lastNotifId", value).apply()
}
