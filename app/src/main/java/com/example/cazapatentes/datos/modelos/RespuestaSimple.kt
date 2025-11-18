package com.example.cazapatentes.datos.modelos

data class RespuestaSimple(
    val ok: Boolean,
    val mensaje: String? = null,
    val error: String? = null
)