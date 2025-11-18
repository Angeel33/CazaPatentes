package com.example.cazapatentes.datos.remoto

import retrofit2.http.*

interface CazaApi {

    // ===== Perfil =====
    @FormUrlEncoded
    @POST("iniciar_sesion.php")
    suspend fun login(
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String
    ): RespuestaLogin

    @FormUrlEncoded
    @POST("registrar.php")
    suspend fun registrar(
        @Field("nombre") nombre: String,
        @Field("correo") correo: String,
        @Field("contrasena") contrasena: String,
        @Field("telefono") telefono: String? = null,
        @Field("direccion") direccion: String? = null
    ): RespuestaRegistro

    @FormUrlEncoded
    @POST("perfil_obtener.php")
    suspend fun obtenerPerfil(@Field("token") token: String): RespuestaPerfil

    @FormUrlEncoded
    @POST("perfil_actualizar.php")
    suspend fun actualizarPerfil(
        @Field("token") token: String,
        @Field("nombre") nombre: String,
        @Field("correo") correo: String,
        @Field("telefono") telefono: String?,
        @Field("direccion") direccion: String?
    ): RespuestaPerfil

    // ===== Denuncias =====
    @FormUrlEncoded
    @POST("denuncia_crear.php")
    suspend fun crearDenuncia(
        @Field("token") token: String,
        @Field("patente") patente: String,
        @Field("marca") marca: String,
        @Field("modelo") modelo: String,
        @Field("anio") anio: Int,
        @Field("color") color: String,
        @Field("recompensa") recompensa: Int,
        @Field("pdi_url") pdiUrl: String
    ): RespCrearDenuncia

    @GET("denuncia_listar.php")
    suspend fun listarDenuncias(@Query("limit") limit: Int = 50): RespListarDenuncias
    @FormUrlEncoded
    @POST("reportes_crear.php")
    suspend fun crearReportePatente(
        @Field("token") token: String,
        @Field("codigo") codigo: String,
        @Field("tipo") tipo: String,
        @Field("notas") notas: String?,
        @Field("lat") lat: Double?,
        @Field("lon") lon: Double?,
        @Field("foto_url") fotoUrl: String?
    ): RespCrearReporte

    @GET("reportes_listar.php")
    suspend fun listarReportes(@Query("limit") limit: Int = 50): RespListarReportes

    @GET("denuncias_patentes.php")
    suspend fun obtenerPatentesDenunciadas(): List<String>


}
