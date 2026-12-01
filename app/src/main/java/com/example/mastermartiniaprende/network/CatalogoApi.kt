package com.example.mastermartiniaprende.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path

interface CatalogoApi {
    @GET("api/courses") suspend fun listarCursos(): List<CursoDto>
    @GET("api/courses/{id}") suspend fun obtenerCurso(@Path("id") id: Int): CursoDto
    @POST("api/courses") suspend fun crearCurso(@Body request: CursoRequest): CursoDto
    @PUT("api/courses/{id}") suspend fun actualizarCurso(@Path("id") id: Int, @Body request: CursoRequest): CursoDto
    @DELETE("api/courses/{id}") suspend fun eliminarCurso(@Path("id") id: Int)
    @POST("api/contact/requests") suspend fun enviarSolicitudProducto(@Body request: SolicitudProductoRequest): SolicitudProductoDto
    @GET("api/contact/requests/admin") suspend fun solicitudesProductoAdmin(): List<SolicitudProductoDto>
    @PATCH("api/contact/requests/admin/{id}/estado")
    suspend fun actualizarEstadoSolicitud(@Path("id") id: Long, @Body request: EstadoSolicitudRequest): SolicitudProductoDto
}
