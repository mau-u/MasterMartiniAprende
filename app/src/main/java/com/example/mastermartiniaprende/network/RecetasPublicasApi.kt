package com.example.mastermartiniaprende.network

import retrofit2.http.GET
import retrofit2.http.Query

interface RecetasPublicasApi {
    @GET("search.php") suspend fun buscar(@Query("s") busqueda: String): RecetaPublicaResponse
}
