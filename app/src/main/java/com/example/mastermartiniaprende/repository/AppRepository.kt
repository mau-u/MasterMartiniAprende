package com.example.mastermartiniaprende.repository

import android.content.ContentResolver
import android.net.Uri
import com.example.mastermartiniaprende.BuildConfig
import android.util.Log
import com.example.mastermartiniaprende.data.local.AppDao
import com.example.mastermartiniaprende.data.local.ClaseCompletadaEntity
import com.example.mastermartiniaprende.data.local.FotoResultadoEntity
import com.example.mastermartiniaprende.data.local.InscripcionEntity
import com.example.mastermartiniaprende.data.local.SessionManager
import com.example.mastermartiniaprende.data.local.UsuarioEntity
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.network.*
import com.example.mastermartiniaprende.repository.LeccionRepository
import com.example.mastermartiniaprende.security.PasswordHasher
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.HttpException

data class DatosUsuarioCursos(
    val cursosInscritos: Set<Int>,
    val clasesCompletadas: Map<Int, Set<Int>>,
    val fotosResultado: Map<Int, String>
)

class AppRepository(
    private val appDao: AppDao,
    private val api: ApiClients,
    private val sessionManager: SessionManager
) {
    suspend fun registrarUsuario(
        nombre: String,
        email: String,
        password: String,
        tipoNegocio: String,
        rol: String = "EMPRENDEDOR",
        tamanioNegocio: String? = null,
        intereses: String? = null
    ): Boolean {
        val emailNormalizado = email.trim().lowercase()
        val registro = RegistroRequest(nombre.trim(), emailNormalizado, password, tipoNegocio.trim(),
            tamanioNegocio, intereses, rol)
        var registradoEnServidor = false
        try {
            val usuarioRemoto = api.usuarios.registrar(registro)
            guardarUsuarioLocal(usuarioRemoto, password)
            registradoEnServidor = true
        } catch (error: HttpException) {
            if (error.code() == 409) return false
            if (error.code() < 500) throw error
        } catch (_: IOException) {
            // Room mantiene el registro disponible cuando el backend no está accesible.
        }

        val salt = PasswordHasher.crearSalt()
        val hash = withContext(Dispatchers.Default) { PasswordHasher.generarHash(password, salt) }
        val fila = UsuarioEntity(emailNormalizado, nombre.trim(), tipoNegocio.trim(), hash, salt,
            tamanioNegocio, intereses, rol)
        val localInsertado = appDao.insertarUsuario(fila) != -1L
        return registradoEnServidor || localInsertado
    }

    suspend fun iniciarSesion(email: String, password: String): Usuario? {
        val emailNormalizado = email.trim().lowercase()
        try {
            val respuesta = api.usuarios.iniciarSesion(LoginRequest(emailNormalizado, password))
            sessionManager.guardarSesion(emailNormalizado, respuesta.token)
            guardarUsuarioLocal(respuesta.usuario, password)
            return respuesta.usuario.aModelo()
        } catch (error: HttpException) {
            Log.w("AuthLogin", "El servicio de usuarios respondió HTTP ${error.code()}")
            if (error.code() in 400..499) return null
            return iniciarSesionLocal(emailNormalizado, password)
        } catch (error: IOException) {
            Log.w("AuthLogin", "Falla de conexión al iniciar sesión: ${error.javaClass.simpleName}: ${error.message}", error)
            return iniciarSesionLocal(emailNormalizado, password)
        }
    }

    suspend fun obtenerUsuarioPorEmail(email: String): Usuario? {
        val token = sessionManager.obtenerToken()
        if (!token.isNullOrBlank()) {
            try {
                val usuario = api.usuarios.miPerfil()
                guardarUsuarioLocal(usuario)
                return usuario.aModelo()
            } catch (error: HttpException) {
                if (error.code() == 401) {
                    sessionManager.cerrarSesion()
                    return null
                }
            } catch (_: IOException) { }
        }
        return appDao.obtenerUsuario(email.trim().lowercase())?.aModelo()
    }

    suspend fun actualizarPerfil(usuario: Usuario): Usuario {
        val request = PerfilRequest(usuario.nombre, usuario.tipoNegocio,
            usuario.tamanioNegocio, usuario.intereses)
        val actualizado = if (!sessionManager.obtenerToken().isNullOrBlank()) {
            api.usuarios.actualizarPerfil(request).also { guardarUsuarioLocal(it) }.aModelo()
        } else usuario
        guardarPerfilLocal(actualizado)
        return actualizado
    }

    suspend fun listarUsuariosAdmin(): List<UsuarioDto> = api.usuarios.listarUsuariosAdmin()

    suspend fun cambiarRolUsuario(id: Long, rol: String): UsuarioDto =
        api.usuarios.cambiarRol(id, CambiarRolRequest(rol))

    suspend fun eliminarUsuarioAdmin(id: Long) = api.usuarios.eliminarUsuario(id)

    suspend fun solicitarRecuperacion(email: String): RecuperarResponse =
        api.usuarios.solicitarRecuperacion(RecuperarRequest(email.trim().lowercase()))

    suspend fun restablecerPassword(email: String, codigo: String, nuevaPassword: String): String =
        api.usuarios.restablecerPassword(RestablecerRequest(email.trim().lowercase(), codigo, nuevaPassword)).mensaje

    suspend fun obtenerCursos(): List<Curso> {
        if (!sessionManager.obtenerToken().isNullOrBlank()) {
            try {
                return api.catalogo.listarCursos().map { it.aModelo() }
            } catch (_: Exception) { }
        }
        return CursoRepository.obtenerCursos()
    }

    suspend fun guardarCurso(request: CursoRequest): Curso {
        return api.catalogo.crearCurso(request).aModelo()
    }

    suspend fun actualizarCurso(id: Int, request: CursoRequest): Curso {
        return api.catalogo.actualizarCurso(id, request).aModelo()
    }

    suspend fun eliminarCurso(id: Int) { api.catalogo.eliminarCurso(id) }

    suspend fun enviarSolicitudProducto(request: SolicitudProductoRequest): SolicitudProductoDto =
        api.catalogo.enviarSolicitudProducto(request)

    suspend fun listarSolicitudesProductoAdmin(): List<SolicitudProductoDto> =
        api.catalogo.solicitudesProductoAdmin()

    suspend fun actualizarEstadoSolicitud(id: Long, estado: String): SolicitudProductoDto =
        api.catalogo.actualizarEstadoSolicitud(id, EstadoSolicitudRequest(estado))

    suspend fun listarPublicacionesComunidad(): List<PublicacionComunidadDto> =
        api.comunidad.listarPublicaciones()

    suspend fun publicarEnComunidad(
        resolver: ContentResolver,
        foto: Uri,
        cursoId: Int,
        cursoTitulo: String,
        nombreAutor: String,
        mensaje: String?
    ): PublicacionComunidadDto = withContext(Dispatchers.IO) {
        val tipo = resolver.getType(foto)?.lowercase() ?: "image/jpeg"
        if (tipo !in setOf("image/jpeg", "image/jpg", "image/png", "image/webp")) {
            throw IllegalArgumentException("Elige una foto JPG, PNG o WebP.")
        }
        val bytes = resolver.openInputStream(foto)?.use { it.readBytes() }
            ?: throw IOException("No se pudo abrir la foto seleccionada.")
        if (bytes.size > 8 * 1024 * 1024) {
            throw IllegalArgumentException("La foto debe pesar menos de 8 MB.")
        }
        val ext = when (tipo) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val body = bytes.toRequestBody(tipo.toMediaType())
        api.comunidad.publicar(
            cursoId.toString().toRequestBody("text/plain".toMediaType()),
            cursoTitulo.toRequestBody("text/plain".toMediaType()),
            nombreAutor.toRequestBody("text/plain".toMediaType()),
            mensaje?.toRequestBody("text/plain".toMediaType()),
            MultipartBody.Part.createFormData("imagen", "resultado.$ext", body)
        )
    }

    suspend fun reaccionarPublicacion(id: Long, meGusta: Boolean): PublicacionComunidadDto =
        if (meGusta) api.comunidad.quitarMeGusta(id) else api.comunidad.darMeGusta(id)

    suspend fun comentarPublicacion(id: Long, nombre: String, contenido: String): PublicacionComunidadDto =
        api.comunidad.comentar(id, ComentarioComunidadRequest(nombre, contenido))

    suspend fun eliminarComentarioComunidad(id: Long): PublicacionComunidadDto =
        api.comunidad.eliminarComentario(id)

    suspend fun descargarFotoComunidad(ruta: String): ByteArray = withContext(Dispatchers.IO) {
        val url = if (ruta.startsWith("http")) ruta
        else "${BuildConfig.BACKEND_HOST.trimEnd('/')}:8085$ruta"
        api.comunidad.descargarFoto(url).use { it.bytes() }
    }

    suspend fun cargarDatosCursos(email: String): DatosUsuarioCursos {
        val normalizado = email.trim().lowercase()
        var inscripciones = appDao.obtenerInscripciones(normalizado)
        var clases = appDao.obtenerClasesCompletadas(normalizado)
        if (!sessionManager.obtenerToken().isNullOrBlank()) {
            try {
                api.inscripciones.misInscripciones().forEach { remote ->
                    appDao.insertarInscripcion(InscripcionEntity(normalizado, remote.cursoId))
                }
                api.progreso.miProgreso().forEach { remote ->
                    appDao.guardarClaseCompletada(ClaseCompletadaEntity(normalizado,
                        remote.cursoId, remote.numeroClase))
                }
                inscripciones = appDao.obtenerInscripciones(normalizado)
                clases = appDao.obtenerClasesCompletadas(normalizado)
            } catch (_: Exception) { }
        }
        val fotos = appDao.obtenerFotosResultado(normalizado)
        return DatosUsuarioCursos(
            cursosInscritos = inscripciones.map { it.cursoId }.toSet(),
            clasesCompletadas = clases.groupBy { it.cursoId }.mapValues { (_, rows) -> rows.map { it.numeroClase }.toSet() },
            fotosResultado = fotos.associate { it.cursoId to it.rutaLocal }
        )
    }

    suspend fun inscribirCurso(email: String, cursoId: Int) {
        val normalizado = email.trim().lowercase()
        appDao.insertarInscripcion(InscripcionEntity(normalizado, cursoId))
        if (!sessionManager.obtenerToken().isNullOrBlank()) api.inscripciones.inscribir(cursoId)
    }

    suspend fun guardarProgresoClase(email: String, cursoId: Int, numeroClase: Int, completada: Boolean) {
        val normalizado = email.trim().lowercase()
        if (completada) {
            appDao.guardarClaseCompletada(ClaseCompletadaEntity(normalizado, cursoId, numeroClase))
        } else {
            appDao.eliminarClaseCompletada(normalizado, cursoId, numeroClase)
        }
        if (!sessionManager.obtenerToken().isNullOrBlank()) {
            api.progreso.marcarClase(cursoId, numeroClase, CompletarClaseRequest(completada))
        }
    }

    suspend fun guardarFotoResultado(email: String, cursoId: Int, rutaLocal: String) {
        appDao.guardarFotoResultado(FotoResultadoEntity(email.trim().lowercase(), cursoId, rutaLocal))
        if (!sessionManager.obtenerToken().isNullOrBlank()) {
            try {
                api.resultados.guardarResultado(ResultadoRequest(cursoId,
                    "Fotografía guardada en este dispositivo.", true))
            } catch (_: Exception) { }
        }
    }

    private suspend fun iniciarSesionLocal(email: String, password: String): Usuario? {
        val entity = appDao.obtenerUsuario(email) ?: return null
        val valid = withContext(Dispatchers.Default) {
            PasswordHasher.verificar(password, entity.passwordSalt, entity.passwordHash)
        }
        if (valid) {
            sessionManager.guardarSesion(email)
            return entity.aModelo()
        }
        return null
    }

    private suspend fun guardarUsuarioLocal(dto: UsuarioDto, password: String? = null) {
        val anterior = appDao.obtenerUsuario(dto.email)
        val salt = anterior?.passwordSalt ?: PasswordHasher.crearSalt()
        val hash = if (password == null) anterior?.passwordHash ?: "" else
            withContext(Dispatchers.Default) { PasswordHasher.generarHash(password, salt) }
        appDao.guardarUsuario(UsuarioEntity(dto.email, dto.nombre, dto.tipoNegocio, hash, salt,
            dto.tamanioNegocio, dto.intereses, dto.rol))
    }

    private suspend fun guardarPerfilLocal(usuario: Usuario) {
        val old = appDao.obtenerUsuario(usuario.email) ?: return
        appDao.guardarUsuario(old.copy(nombre = usuario.nombre, tipoNegocio = usuario.tipoNegocio,
            tamanioNegocio = usuario.tamanioNegocio, intereses = usuario.intereses, rol = usuario.rol))
    }

    private fun UsuarioDto.aModelo() = Usuario(nombre, email, tipoNegocio, tamanioNegocio, intereses, rol)
    private fun UsuarioEntity.aModelo() = Usuario(nombre, email, tipoNegocio, tamanioNegocio, intereses, rol)
    private fun CursoDto.aModelo() = Curso(
        id = id,
        titulo = titulo,
        categoria = categoria,
        descripcion = descripcion,
        nivel = nivel,
        cantidadClases = cantidadClases,
        imagenKey = imagenKey,
        instructorEmail = instructorEmail,
        clases = clases.orEmpty().map { contenido ->
            com.example.mastermartiniaprende.model.ClaseCurso(
                titulo = contenido.titulo,
                descripcion = contenido.descripcion,
                duracionMinutos = contenido.duracionMinutos,
                materiales = contenido.materiales.orEmpty(),
                ingredientes = contenido.ingredientes.orEmpty(),
                rendimiento = contenido.rendimiento,
                pasos = contenido.pasos.orEmpty(),
                consejos = contenido.consejos.orEmpty()
            )
        }
    )
}
