package com.example.cazapatentes.datos.remoto

import com.example.cazapatentes.datos.modelos.UsuarioMin

data class DenunciaRemota(
    val id: Int,
    val patente: String,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val color: String,
    val recompensa: Int,
    val pdi_url: String?,
    val created_at: String?
)

data class RespCrearDenuncia(
    val ok: Boolean,
    val mensaje: String? = null,
    val id: Int? = null
)

data class RespListarDenuncias(
    val ok: Boolean,
    val mensaje: String? = null,
    val items: List<DenunciaRemota> = emptyList()
)

data class ReporteRemoto(
    val id: Int,
    val codigo: String,
    val tipo: String,
    val estado: String,
    val notas: String?,
    val lat: Double?,
    val lon: Double?,
    val foto_url: String?,
    val usuario_id: Int,
    val creado_en: String?
)

data class RespCrearReporte(
    val ok: Boolean,
    val mensaje: String? = null,
    val id: Int? = null
)

data class RespListarReportes(
    val ok: Boolean,
    val mensaje: String? = null,
    val items: List<ReporteRemoto> = emptyList()
)

data class RespuestaLogin(
    val ok: Boolean,
    val mensaje: String?,
    val token: String?,
    val usuario: UsuarioMin?
)

data class RespuestaRegistro(
    val ok: Boolean,
    val mensaje: String?,
    val token: String?,
    val usuario: UsuarioMin?
)

data class RespuestaPerfil(
    val ok: Boolean,
    val mensaje: String?,
    val usuario: UsuarioMin?
)
