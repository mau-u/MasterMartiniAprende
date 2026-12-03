package com.example.mastermartiniaprende.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url

interface ComunidadApi {
    @GET("api/results/community/posts")
    suspend fun listarPublicaciones(): List<PublicacionComunidadDto>

    @Multipart
    @POST("api/results/community/posts")
    suspend fun publicar(
        @Part("cursoId") cursoId: RequestBody,
        @Part("cursoTitulo") cursoTitulo: RequestBody,
        @Part("nombreAutor") nombreAutor: RequestBody,
        @Part("mensaje") mensaje: RequestBody?,
        @Part imagen: MultipartBody.Part
    ): PublicacionComunidadDto

    @POST("api/results/community/posts/{id}/likes")
    suspend fun darMeGusta(@Path("id") id: Long): PublicacionComunidadDto

    @DELETE("api/results/community/posts/{id}/likes")
    suspend fun quitarMeGusta(@Path("id") id: Long): PublicacionComunidadDto

    @POST("api/results/community/posts/{id}/comments")
    suspend fun comentar(@Path("id") id: Long, @Body request: ComentarioComunidadRequest): PublicacionComunidadDto

    @DELETE("api/results/community/comments/{id}")
    suspend fun eliminarComentario(@Path("id") id: Long): PublicacionComunidadDto

    @Streaming
    @GET
    suspend fun descargarFoto(@Url url: String): ResponseBody
}
