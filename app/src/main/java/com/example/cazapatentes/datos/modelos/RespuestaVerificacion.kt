package com.example.cazapatentes.datos.modelos

data class RespuestaVerificacion(
    val ok: Boolean,
    val encontrada: Boolean? = null,
    val patente: PatenteRemota? = null,
    val error: String? = null
)

data class PatenteRemota(
    val id: Int,
    val codigo: String,
    val formato: String,
    val estado: String,
    val tipo: String,
    val fuente: String?,
    val notas: String?,
    val creado_en: String,
    val actualizado_en: String?
)
