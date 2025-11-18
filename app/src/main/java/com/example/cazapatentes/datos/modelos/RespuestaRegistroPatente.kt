package com.example.cazapatentes.datos.modelos

data class RespuestaRegistroPatente(
    val ok: Boolean,
    val mensaje: String? = null,
    val patente: String? = null,
    val estado: String? = null,
    val tipo: String? = null,
    val error: String? = null
)
