package com.jmore.proyecto_final_2750.data.local

import android.content.Context
import com.jmore.proyecto_final_2750.domain.model.Usuario
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("turno24_session", Context.MODE_PRIVATE)

    fun guardarSesion(usuario: Usuario) {
        prefs.edit()
            .putBoolean("logged_in", true)
            .putBoolean("es_invitado", usuario.esInvitado)
            .putString("id", usuario.id)
            .putString("nombre", usuario.nombre)
            .putString("correo", usuario.correo)
            .putString("telefono", usuario.telefono)
            .putString("rol", usuario.rol)
            .putString("ruc", usuario.ruc)
            .putString("tienda_id", usuario.tiendaId)
            .apply()
    }

    fun obtenerSesion(): Usuario? {
        if (!prefs.getBoolean("logged_in", false)) return null
        return Usuario(
            id = prefs.getString("id", "").orEmpty(),
            nombre = prefs.getString("nombre", "Usuario").orEmpty(),
            correo = prefs.getString("correo", "").orEmpty(),
            telefono = prefs.getString("telefono", "").orEmpty(),
            rol = prefs.getString("rol", "CLIENTE").orEmpty(),
            ruc = prefs.getString("ruc", "").orEmpty(),
            tiendaId = prefs.getString("tienda_id", "").orEmpty(),
            esInvitado = prefs.getBoolean("es_invitado", false)
        )
    }

    fun cerrarSesion() {
        val darkMode = isDarkMode()
        val radio = obtenerRadioKm()
        prefs.edit()
            .clear()
            .putBoolean("dark_mode", darkMode)
            .putFloat("radio_km", radio)
            .apply()
    }

    fun guardarDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)

    fun guardarRadioKm(km: Float) {
        prefs.edit().putFloat("radio_km", km).apply()
    }

    fun obtenerRadioKm(): Float = prefs.getFloat("radio_km", 0f)
}