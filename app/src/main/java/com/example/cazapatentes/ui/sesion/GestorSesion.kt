package com.example.cazapatentes.ui.sesion

import android.content.Context
import com.example.cazapatentes.datos.modelos.UsuarioMin
import com.google.gson.Gson

class GestorSesion(private val ctx: Context) {

    private val prefs = ctx.getSharedPreferences("cazapatentes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun guardarSesionIniciada(valor: Boolean) {
        prefs.edit().putBoolean("sesion_iniciada", valor).apply()
    }

    fun sesionIniciada(): Boolean = prefs.getBoolean("sesion_iniciada", false)

    fun guardarUsuario(usuario: UsuarioMin) {
        prefs.edit().putString("usuario_json", gson.toJson(usuario)).apply()
    }

    fun leerUsuario(): UsuarioMin? {
        val json = prefs.getString("usuario_json", null) ?: return null
        return runCatching { gson.fromJson(json, UsuarioMin::class.java) }.getOrNull()
    }

    fun limpiarSesion() {
        prefs.edit().remove("usuario_json").putBoolean("sesion_iniciada", false).apply()
    }

    fun guardarToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }
    fun leerToken(): String? = prefs.getString("token", null)

}
