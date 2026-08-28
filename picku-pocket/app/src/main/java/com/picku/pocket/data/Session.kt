package com.picku.pocket.data

import android.content.Context

/** Sesión y preferencias (SharedPreferences). */
class Session(context: Context) {

    private val prefs = context.getSharedPreferences("picku", Context.MODE_PRIVATE)

    val token: String? get() = prefs.getString("token", null)
    val nombre: String? get() = prefs.getString("nombre", null)
    val username: String? get() = prefs.getString("username", null)
    val empresa: String? get() = prefs.getString("empresa", null)
    val perfiles: List<String>
        get() = prefs.getString("perfiles", "").orEmpty().split(",").filter { it.isNotBlank() }

    val isLoggedIn: Boolean get() = !token.isNullOrBlank()

    fun saveSession(token: String, username: String, nombre: String, empresa: String?, perfiles: List<String>) {
        prefs.edit()
            .putString("token", token)
            .putString("username", username)
            .putString("nombre", nombre)
            .putString("empresa", empresa ?: "")
            .putString("perfiles", perfiles.joinToString(","))
            .apply()
    }

    fun clear() {
        prefs.edit()
            .remove("token").remove("username").remove("nombre").remove("empresa").remove("perfiles")
            .apply()
    }

    /** Tema: null = seguir el del sistema. */
    var darkTheme: Boolean?
        get() = if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null
        set(value) {
            if (value == null) prefs.edit().remove("dark").apply()
            else prefs.edit().putBoolean("dark", value).apply()
        }
}
