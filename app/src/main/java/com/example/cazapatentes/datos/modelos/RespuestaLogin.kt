package com.example.cazapatentes.datos.modelos

import com.google.gson.annotations.SerializedName
data class RespuestaLogin(

    @SerializedName(value = "exito", alternate = ["success"])
    val exito: Boolean? = null,
    @SerializedName(value = "usuario_id", alternate = ["user_id"])
    val usuarioId: Int? = null,
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("usuario")
    val usuario: UsuarioWire? = null,
    @SerializedName("nombre")
    val nombre: String? = null,
    @SerializedName("correo")
    val correo: String? = null,
    @SerializedName("telefono")
    val telefono: String? = null,
    @SerializedName("direccion")
    val direccion: String? = null,
    @SerializedName(value = "mensaje", alternate = ["message"])
    val mensaje: String? = null
)
data class UsuarioWire(
    @SerializedName(value = "id",    alternate = ["usuario_id","user_id"])
    val id: Int? = null,
    @SerializedName("nombre")   val nombre: String? = null,
    @SerializedName("correo")   val correo: String? = null,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("direccion")val direccion: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null
)
fun RespuestaLogin.asUsuarioMin(
    correoEntrada: String = ""
): UsuarioMin {
    val u = this.usuario
    val id = this.usuarioId ?: u?.id ?: 0
    val nombre = this.nombre ?: u?.nombre ?: ""
    val correo = this.correo ?: u?.correo ?: correoEntrada
    val telefono = this.telefono ?: u?.telefono
    val direccion = this.direccion ?: u?.direccion
    val avatar = u?.avatarUrl
    return UsuarioMin(id, nombre, correo, telefono, direccion, avatar)
}
