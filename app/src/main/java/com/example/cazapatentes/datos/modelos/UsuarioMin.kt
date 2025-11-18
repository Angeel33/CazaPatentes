package com.example.cazapatentes.datos.modelos

data class UsuarioMin(
    val id: Int = 0,
    val nombre: String = "",
    val correo: String = "",
    val telefono: String? = null,
    val direccion: String? = null,
    val avatarUrl: String? = null
)
