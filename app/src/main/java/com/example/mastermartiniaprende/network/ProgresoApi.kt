package com.example.mastermartiniaprende.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProgresoApi {
    @GET("api/progress/me") suspend fun miProgreso(): List<ClaseProgresoDto>
    @GET("api/progress/{cursoId}") suspend fun progresoCurso(@Path("cursoId") cursoId: Int): List<ClaseProgresoDto>
    @PUT("api/progress/{cursoId}/lessons/{numero}")
    suspend fun marcarClase(
        @Path("cursoId") cursoId: Int,
        @Path("numero") numero: Int,
        @Body request: CompletarClaseRequest
    ): List<ClaseProgresoDto>
}
