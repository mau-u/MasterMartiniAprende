package com.example.mastermartiniaprende.network

import com.example.mastermartiniaprende.BuildConfig
import com.example.mastermartiniaprende.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiClients(sessionManager: SessionManager) {
    private val backendClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val token = sessionManager.obtenerToken()
            val request = chain.request().newBuilder().apply {
                if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
            }.build()
            chain.proceed(request)
        }
        .build()

    private fun backend(port: Int): Retrofit = Retrofit.Builder()
        .baseUrl("${BuildConfig.BACKEND_HOST.trimEnd('/')}:$port/")
        .client(backendClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val usuarios: UsuariosApi = backend(8081).create(UsuariosApi::class.java)
    val catalogo: CatalogoApi = backend(8082).create(CatalogoApi::class.java)
    val inscripciones: InscripcionesApi = backend(8083).create(InscripcionesApi::class.java)
    val progreso: ProgresoApi = backend(8084).create(ProgresoApi::class.java)
    val resultados: ResultadosApi = backend(8085).create(ResultadosApi::class.java)
    val comunidad: ComunidadApi = backend(8085).create(ComunidadApi::class.java)

    val recetasPublicas: RecetasPublicasApi = Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RecetasPublicasApi::class.java)
}
