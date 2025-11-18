package com.example.cazapatentes.datos.remoto

import com.example.cazapatentes.datos.modelos.UsuarioMin
import android.util.Log

object RepositorioUsuarioRemoto {
    private val api = ApiClient.api

    // ----- Perfil -----
    suspend fun login(correo: String, pass: String) =
        runCatching { api.login(correo, pass) }

    suspend fun registrar(nombre: String, correo: String, pass: String, telefono: String?, direccion: String?) =
        runCatching { api.registrar(nombre, correo, pass, telefono, direccion) }

    suspend fun obtenerPerfil(token: String): Result<UsuarioMin> = runCatching {
        val r = api.obtenerPerfil(token)
        if (!r.ok || r.usuario == null) error(r.mensaje ?: "No se pudo obtener el perfil")
        r.usuario
    }

    suspend fun actualizarPerfil(
        token: String, nombre: String, correo: String, telefono: String?, direccion: String?
    ): Result<UsuarioMin> = runCatching {
        val r = api.actualizarPerfil(token, nombre, correo, telefono, direccion)
        if (!r.ok || r.usuario == null) error(r.mensaje ?: "No se pudo actualizar el perfil")
        r.usuario
    }

    // ----- Denuncias -----
    suspend fun crearDenuncia(
        token: String, patente: String, marca: String, modelo: String,
        anio: Int, color: String, recompensa: Int, pdiUrl: String
    ): Result<RespCrearDenuncia> = runCatching { api.crearDenuncia(token, patente, marca, modelo, anio, color, recompensa, pdiUrl) }

    suspend fun listarDenuncias(limit: Int = 50): Result<List<DenunciaRemota>> = runCatching {
        val r = api.listarDenuncias(limit)
        if (!r.ok) error(r.mensaje ?: "Error al listar denuncias")
        r.items
    }

    // ----- Reportes -----
    suspend fun crearReportePatente(
        token: String,
        codigo: String,
        tipo: String,
        notas: String?,
        lat: Double?,
        lon: Double?,
        fotoUrl: String?
    ): Result<Unit> = runCatching {
        val r = api.crearReportePatente(token, codigo, tipo, notas, lat, lon, fotoUrl)
        if (!r.ok) error(r.mensaje ?: "No se pudo crear el reporte")
        Unit
    }

    suspend fun listarReportes(limit: Int = 50): Result<List<ReporteRemoto>> = runCatching {
        val r = api.listarReportes(limit)
        if (!r.ok) error(r.mensaje ?: "Error al listar reportes")
        r.items
    }


    suspend fun obtenerPatentesDenunciadas(): Result<List<String>> =
        runCatching {
            ApiClient.api.obtenerPatentesDenunciadas()
        }

}
