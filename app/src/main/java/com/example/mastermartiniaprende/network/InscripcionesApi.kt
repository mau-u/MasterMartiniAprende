package com.example.mastermartiniaprende.network

import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface InscripcionesApi {
    @GET("api/enrollments/me") suspend fun misInscripciones(): List<InscripcionDto>
    @POST("api/enrollments/{cursoId}") suspend fun inscribir(@Path("cursoId") cursoId: Int): InscripcionDto
    @DELETE("api/enrollments/{cursoId}") suspend fun cancelar(@Path("cursoId") cursoId: Int)
}
