package com.example.mastermartiniaprende.network

import com.google.gson.annotations.SerializedName

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val tipoNegocio: String,
    val tamanioNegocio: String? = null,
    val intereses: String? = null,
    val rol: String
)

data class LoginRequest(val email: String, val password: String)
data class PerfilRequest(
    val nombre: String,
    val tipoNegocio: String,
    val tamanioNegocio: String? = null,
    val intereses: String? = null
)
data class CambiarRolRequest(val rol: String)

data class RecuperarRequest(val email: String)
data class RestablecerRequest(val email: String, val codigo: String, val nuevaPassword: String)
data class RecuperarResponse(val mensaje: String, val codigoDesarrollo: String? = null)
data class MensajeResponse(val mensaje: String)
data class AuthResponse(val token: String, val usuario: UsuarioDto)
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val tipoNegocio: String,
    val tamanioNegocio: String?,
    val intereses: String?,
    val rol: String
)

data class CursoDto(
    val id: Int,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val nivel: String,
    val cantidadClases: Int,
    val imagenKey: String?,
    val instructorEmail: String?,
    val clases: List<ClaseCursoDto>? = null
)

data class ClaseCursoDto(
    val titulo: String,
    val descripcion: String,
    val duracionMinutos: Int,
    val materiales: List<String>? = emptyList(),
    val ingredientes: List<String>? = emptyList(),
    val rendimiento: String? = null,
    val pasos: List<String>? = emptyList(),
    val consejos: List<String>? = emptyList()
)

data class CursoRequest(
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val nivel: String,
    val cantidadClases: Int,
    val imagenKey: String?,
    val clases: List<ClaseCursoDto> = emptyList()
)
data class SolicitudProductoRequest(
    val nombre: String,
    val correo: String,
    val telefono: String?,
    val tipoNegocio: String?,
    val productosSeleccionados: String,
    val mensaje: String?,
    val subtotalReferencia: Int
)
data class SolicitudProductoDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String?,
    val tipoNegocio: String?,
    val productosSeleccionados: String,
    val mensaje: String?,
    val subtotalReferencia: Int,
    val estado: String,
    val creadaEn: String
)
data class EstadoSolicitudRequest(val estado: String)
data class ComentarioComunidadRequest(val nombreAutor: String, val contenido: String)
data class ComentarioComunidadDto(
    val id: Long,
    val nombreAutor: String,
    val usuarioEmail: String,
    val contenido: String,
    val creadoEn: String
)
data class PublicacionComunidadDto(
    val id: Long,
    val nombreAutor: String,
    val usuarioEmail: String,
    val cursoId: Int,
    val cursoTitulo: String,
    val mensaje: String?,
    val imagenUrl: String,
    val cantidadMeGusta: Long,
    val meGusta: Boolean,
    val creadaEn: String,
    val comentarios: List<ComentarioComunidadDto>
)
data class InscripcionDto(val id: Long, val cursoId: Int, val creadaEn: String)
data class ClaseProgresoDto(val cursoId: Int, val numeroClase: Int, val completadaEn: String)
data class CompletarClaseRequest(val completada: Boolean)
data class ResultadoRequest(val cursoId: Int, val nota: String?, val fotoGuardadaEnDispositivo: Boolean)
data class ResultadoDto(
    val id: Long,
    val cursoId: Int,
    val nota: String?,
    val fotoGuardadaEnDispositivo: Boolean,
    val creadoEn: String
)

data class RecetaPublicaResponse(val meals: List<RecetaPublicaDto>?)
data class RecetaPublicaDto(
    @SerializedName("idMeal") val id: String,
    @SerializedName("strMeal") val nombre: String,
    @SerializedName("strCategory") val categoria: String?,
    @SerializedName("strArea") val origen: String?,
    @SerializedName("strInstructions") val instrucciones: String?,
    @SerializedName("strMealThumb") val imagenUrl: String?
)
