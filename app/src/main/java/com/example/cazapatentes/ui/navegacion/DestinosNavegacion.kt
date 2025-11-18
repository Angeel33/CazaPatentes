package com.example.cazapatentes.ui.navegacion

import android.net.Uri

object DestinosNavegacion {
    // Auth
    const val PANTALLA_INICIO_SESION = "inicio_sesion"
    const val PANTALLA_REGISTRO = "registro"

    // Main
    const val PANTALLA_PRINCIPAL  = "principal"
    const val PANTALLA_HISTORIAL  = "historial"
    const val PANTALLA_PERFIL     = "perfil"
    const val PANTALLA_ESCANEO    = "escaneo"
    const val PANTALLA_REPORTE    = "reporte_patente"

    object Args {
        const val PATENTE = "patente"
        const val LAT     = "lat"
        const val LON     = "lon"
    }

    fun rutaReporte(patente: String?, lat: Double? = null, lon: Double? = null): String {
        val q = mutableListOf<String>()
        if (!patente.isNullOrBlank()) q += "${Args.PATENTE}=${Uri.encode(patente)}"
        if (lat != null) q += "${Args.LAT}=$lat"
        if (lon != null) q += "${Args.LON}=$lon"
        return if (q.isEmpty()) PANTALLA_REPORTE else "$PANTALLA_REPORTE?${q.joinToString("&")}"
    }
}
