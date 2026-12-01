package com.example.mastermartiniaprende.data.local

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context
        .applicationContext
        .getSharedPreferences(
            "master_martini_session",
            Context.MODE_PRIVATE
        )

    fun guardarSesion(email: String, token: String? = null) {
        preferences.edit()
            .putString("usuario_email", email.trim())
            .apply { if (!token.isNullOrBlank()) putString("access_token", token) }
            .apply()
    }

    fun guardarToken(token: String) {
        preferences.edit().putString("access_token", token).apply()
    }

    fun obtenerToken(): String? = preferences.getString("access_token", null)

    fun obtenerEmailSesion(): String? {
        return preferences.getString("usuario_email", null)
    }

    fun haySesionActiva(): Boolean {
        return !obtenerEmailSesion().isNullOrBlank()
    }

    fun cerrarSesion() {
        preferences.edit()
            .remove("usuario_email")
            .remove("access_token")
            .apply()
    }
}
