package com.example.dsy1105_005d.data.remote

import com.example.dsy1105_005d.data.local.entity.CategoriaEntity
import com.example.dsy1105_005d.data.local.entity.ComentarioEntity
import com.example.dsy1105_005d.data.local.entity.SolicitudEntity
import com.example.dsy1105_005d.data.local.entity.UserEntity
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz de API REST para el sistema de Gestión y Seguimiento de Solicitudes (Caso DSY1105).
 * Preparada para la comunicación con backend Spring Boot / Microservicios REST.
 */
interface SolicitudApiService {

    @GET("api/solicitudes")
    suspend fun getAllSolicitudes(): Response<List<SolicitudEntity>>

    @GET("api/solicitudes/{id}")
    suspend fun getSolicitudById(@Path("id") id: Long): Response<SolicitudEntity>

    @POST("api/solicitudes")
    suspend fun createSolicitud(@Body solicitud: SolicitudEntity): Response<SolicitudEntity>

    @PUT("api/solicitudes/{id}")
    suspend fun updateSolicitud(@Path("id") id: Long, @Body solicitud: SolicitudEntity): Response<SolicitudEntity>

    @DELETE("api/solicitudes/{id}")
    suspend fun deleteSolicitud(@Path("id") id: Long): Response<Unit>

    @GET("api/categorias")
    suspend fun getAllCategorias(): Response<List<CategoriaEntity>>

    @GET("api/solicitudes/{id}/comentarios")
    suspend fun getComentariosBySolicitud(@Path("id") solicitudId: Long): Response<List<ComentarioEntity>>

    @POST("api/solicitudes/{id}/comentarios")
    suspend fun createComentario(@Path("id") solicitudId: Long, @Body comentario: ComentarioEntity): Response<ComentarioEntity>

    @POST("api/usuarios/login")
    suspend fun loginUser(@Body user: UserEntity): Response<UserEntity>

    @POST("api/usuarios/registro")
    suspend fun registerUser(@Body user: UserEntity): Response<UserEntity>
}
