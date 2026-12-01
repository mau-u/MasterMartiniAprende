package com.example.mastermartiniaprende.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.PUT

interface UsuariosApi {
    @POST("api/auth/register") suspend fun registrar(@Body request: RegistroRequest): UsuarioDto
    @POST("api/auth/login") suspend fun iniciarSesion(@Body request: LoginRequest): AuthResponse
    @GET("api/users/me") suspend fun miPerfil(): UsuarioDto
    @PUT("api/users/me") suspend fun actualizarPerfil(@Body request: PerfilRequest): UsuarioDto
    @GET("api/admin/users") suspend fun listarUsuariosAdmin(): List<UsuarioDto>
    @PATCH("api/admin/users/{id}/role")
    suspend fun cambiarRol(@Path("id") id: Long, @Body request: CambiarRolRequest): UsuarioDto
    @DELETE("api/admin/users/{id}") suspend fun eliminarUsuario(@Path("id") id: Long)
    @POST("api/auth/password/forgot") suspend fun solicitarRecuperacion(@Body request: RecuperarRequest): RecuperarResponse
    @POST("api/auth/password/reset") suspend fun restablecerPassword(@Body request: RestablecerRequest): MensajeResponse
}
