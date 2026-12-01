package com.example.mastermartiniaprende.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ResultadosApi {
    @POST("api/results") suspend fun guardarResultado(@Body request: ResultadoRequest): ResultadoDto
    @GET("api/results/me") suspend fun misResultados(): List<ResultadoDto>
    @DELETE("api/results/{id}") suspend fun eliminar(@Path("id") id: Long)
}
