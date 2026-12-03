package com.example.mastermartiniaprende

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import com.example.mastermartiniaprende.data.local.AppDao
import com.example.mastermartiniaprende.data.local.ClaseCompletadaEntity
import com.example.mastermartiniaprende.data.local.FotoResultadoEntity
import com.example.mastermartiniaprende.data.local.InscripcionEntity
import com.example.mastermartiniaprende.data.local.SessionManager
import com.example.mastermartiniaprende.data.local.UsuarioEntity
import com.example.mastermartiniaprende.network.ApiClients
import com.example.mastermartiniaprende.network.AuthResponse
import com.example.mastermartiniaprende.network.CatalogoApi
import com.example.mastermartiniaprende.network.ClaseProgresoDto
import com.example.mastermartiniaprende.network.CompletarClaseRequest
import com.example.mastermartiniaprende.network.ComunidadApi
import com.example.mastermartiniaprende.network.ComentarioComunidadRequest
import com.example.mastermartiniaprende.network.CursoDto
import com.example.mastermartiniaprende.network.CursoRequest
import com.example.mastermartiniaprende.network.EstadoSolicitudRequest
import com.example.mastermartiniaprende.network.InscripcionesApi
import com.example.mastermartiniaprende.network.InscripcionDto
import com.example.mastermartiniaprende.network.LoginRequest
import com.example.mastermartiniaprende.network.MensajeResponse
import com.example.mastermartiniaprende.network.PerfilRequest
import com.example.mastermartiniaprende.network.ProgresoApi
import com.example.mastermartiniaprende.network.PublicacionComunidadDto
import com.example.mastermartiniaprende.network.RecuperarResponse
import com.example.mastermartiniaprende.network.RegistroRequest
import com.example.mastermartiniaprende.network.ResultadoDto
import com.example.mastermartiniaprende.network.ResultadoRequest
import com.example.mastermartiniaprende.network.ResultadosApi
import com.example.mastermartiniaprende.network.SolicitudProductoDto
import com.example.mastermartiniaprende.network.SolicitudProductoRequest
import com.example.mastermartiniaprende.network.UsuarioDto
import com.example.mastermartiniaprende.network.UsuariosApi
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.security.PasswordHasher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.io.ByteArrayInputStream
import java.io.IOException

class AppRepositoryCoverageTest {
    private lateinit var dao: AppDao
    private lateinit var api: ApiClients
    private lateinit var users: UsuariosApi
    private lateinit var catalog: CatalogoApi
    private lateinit var community: ComunidadApi
    private lateinit var enrollments: InscripcionesApi
    private lateinit var progress: ProgresoApi
    private lateinit var results: ResultadosApi
    private lateinit var session: SessionManager
    private lateinit var repository: AppRepository

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        api = mockk()
        users = mockk(relaxed = true)
        catalog = mockk(relaxed = true)
        community = mockk(relaxed = true)
        enrollments = mockk(relaxed = true)
        progress = mockk(relaxed = true)
        results = mockk(relaxed = true)
        session = mockk(relaxed = true)
        every { api.usuarios } returns users
        every { api.catalogo } returns catalog
        every { api.comunidad } returns community
        every { api.inscripciones } returns enrollments
        every { api.progreso } returns progress
        every { api.resultados } returns results
        every { session.obtenerToken() } returns null
        mockkObject(PasswordHasher)
        mockkStatic(Log::class)
        every { Log.w("AuthLogin", any<String>()) } returns 0
        every { Log.w("AuthLogin", any<String>(), any<Throwable>()) } returns 0
        repository = AppRepository(dao, api, session)
    }

    @After
    fun tearDown() {
        unmockkObject(PasswordHasher)
        unmockkStatic(Log::class)
    }

    private fun usuarioDto(email: String = "ana@demo.cl") = UsuarioDto(
        7, "Ana", email, "Pastelería", null, null, "INSTRUCTOR"
    )

    private fun usuarioEntity(hash: String = "hash", salt: String = "salt") = UsuarioEntity(
        "ana@demo.cl", "Ana", "Pastelería", hash, salt, rol = "INSTRUCTOR"
    )

    private fun errorHttp(status: Int): HttpException = mockk<HttpException>().also { error ->
        every { error.code() } returns status
    }

    private fun publicacion() = PublicacionComunidadDto(
        1, "Ana", "ana@demo.cl", 3, "Chocolate", "Buen curso", "/foto.jpg", 0,
        false, "2026-12-01", emptyList()
    )

    private fun solicitud() = SolicitudProductoDto(
        2, "Ana", "ana@demo.cl", null, "Pastelería", "Moldes", null, 12000,
        "PENDIENTE", "2026-12-01"
    )

    @Test
    fun registroRemotoNormalizaDatosYPersisteLaCuenta() = runBlocking {
        every { PasswordHasher.crearSalt() } returns "salt-new"
        every { PasswordHasher.generarHash("clave", "salt-new") } returns "hash-new"
        coEvery { users.registrar(any()) } returns usuarioDto()
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns null
        coEvery { dao.insertarUsuario(any()) } returns 1L

        val ok = repository.registrarUsuario(
            " Ana ", " ANA@DEMO.CL ", "clave", " Pastelería ", "INSTRUCTOR"
        )

        assertTrue(ok)
        coVerify { users.registrar(match<RegistroRequest> {
            it.nombre == "Ana" && it.email == "ana@demo.cl" && it.tipoNegocio == "Pastelería"
        }) }
        coVerify { dao.guardarUsuario(match { it.email == "ana@demo.cl" && it.passwordHash == "hash-new" }) }
        coVerify { dao.insertarUsuario(match { it.email == "ana@demo.cl" && it.rol == "INSTRUCTOR" }) }
    }

    @Test
    fun registroDuplicadoNoCreaCuentaLocal() = runBlocking {
        coEvery { users.registrar(any()) } throws errorHttp(409)

        assertFalse(repository.registrarUsuario("Ana", "ANA@DEMO.CL", "clave", "Pastelería"))
        coVerify(exactly = 0) { dao.insertarUsuario(any()) }
    }

    @Test
    fun errorDeRegistroClienteSePropaga() {
        coEvery { users.registrar(any()) } throws errorHttp(422)

        assertThrows(HttpException::class.java) {
            runBlocking { repository.registrarUsuario("Ana", "ana@demo.cl", "clave", "Pastelería") }
        }
        coVerify(exactly = 0) { dao.insertarUsuario(any()) }
    }

    @Test
    fun errorDeConexionAlRegistrarPermiteGuardarLocalmente() = runBlocking {
        every { PasswordHasher.crearSalt() } returns "salt-new"
        every { PasswordHasher.generarHash("clave", "salt-new") } returns "hash-new"
        coEvery { users.registrar(any()) } throws IOException("sin conexión")
        coEvery { dao.insertarUsuario(any()) } returns 1L

        assertTrue(repository.registrarUsuario(" Ana ", " ANA@DEMO.CL ", "clave", "Panadería"))
        coVerify { dao.insertarUsuario(match { it.email == "ana@demo.cl" && it.passwordHash == "hash-new" }) }
    }

    @Test
    fun error500AlRegistrarTambienUsaElAlmacenamientoLocal() = runBlocking {
        every { PasswordHasher.crearSalt() } returns "salt-new"
        every { PasswordHasher.generarHash("clave", "salt-new") } returns "hash-new"
        coEvery { users.registrar(any()) } throws errorHttp(500)
        coEvery { dao.insertarUsuario(any()) } returns 1L

        assertTrue(repository.registrarUsuario("Ana", "ana@demo.cl", "clave", "Panadería"))
        coVerify(exactly = 1) { dao.insertarUsuario(any()) }
    }

    @Test
    fun inicioSesionRemotoGuardaTokenYUsuario() = runBlocking {
        every { PasswordHasher.crearSalt() } returns "salt-new"
        every { PasswordHasher.generarHash("clave", "salt-new") } returns "hash-new"
        coEvery { users.iniciarSesion(any()) } returns AuthResponse("jwt-1", usuarioDto())
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns null

        val actual = repository.iniciarSesion(" ANA@DEMO.CL ", "clave")

        assertNotNull(actual)
        assertEquals("ana@demo.cl", actual?.email)
        coVerify { users.iniciarSesion(LoginRequest("ana@demo.cl", "clave")) }
        verify { session.guardarSesion("ana@demo.cl", "jwt-1") }
        coVerify { dao.guardarUsuario(match { it.email == "ana@demo.cl" && it.passwordHash == "hash-new" }) }
    }

    @Test
    fun errorHttpDeClienteAlIniciarSesionNoUsaLaCuentaLocal() = runBlocking {
        coEvery { users.iniciarSesion(any()) } throws errorHttp(401)

        assertNull(repository.iniciarSesion(" ANA@DEMO.CL ", "clave"))
        coVerify(exactly = 0) { dao.obtenerUsuario(any()) }
    }

    @Test
    fun errorDeServidorAlIniciarSesionIntentaLaCuentaLocal() = runBlocking {
        coEvery { users.iniciarSesion(any()) } throws errorHttp(503)
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns null

        assertNull(repository.iniciarSesion("ANA@DEMO.CL", "clave"))
        coVerify { dao.obtenerUsuario("ana@demo.cl") }
        verify { Log.w("AuthLogin", match<String> { it.contains("503") }) }
    }

    @Test
    fun inicioSesionLocalValidoDevuelveUsuarioYGuardaEmail() = runBlocking {
        coEvery { users.iniciarSesion(any()) } throws IOException("sin conexión")
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns usuarioEntity()
        every { PasswordHasher.verificar("clave", "salt", "hash") } returns true

        val actual = repository.iniciarSesion(" ANA@DEMO.CL ", "clave")

        assertEquals("ana@demo.cl", actual?.email)
        verify { session.guardarSesion("ana@demo.cl") }
        verify { Log.w("AuthLogin", match<String> { it.contains("IOException") }, any<Throwable>()) }
    }

    @Test
    fun inicioSesionLocalRechazaClaveIncorrecta() = runBlocking {
        coEvery { users.iniciarSesion(any()) } throws IOException("sin conexión")
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns usuarioEntity()
        every { PasswordHasher.verificar("otra", "salt", "hash") } returns false

        assertNull(repository.iniciarSesion("ana@demo.cl", "otra"))
        verify(exactly = 0) { session.guardarSesion(any(), any()) }
    }

    @Test
    fun obtienePerfilRemotoYActualizaLaBaseLocal() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        every { PasswordHasher.crearSalt() } returns "salt-new"
        coEvery { users.miPerfil() } returns usuarioDto()
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns null

        val actual = repository.obtenerUsuarioPorEmail(" ANA@DEMO.CL ")

        assertEquals("ana@demo.cl", actual?.email)
        coVerify { dao.guardarUsuario(match { it.email == "ana@demo.cl" && it.rol == "INSTRUCTOR" }) }
    }

    @Test
    fun perfil401CierraSesionYNoUsaDatosLocales() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        coEvery { users.miPerfil() } throws errorHttp(401)

        assertNull(repository.obtenerUsuarioPorEmail("ana@demo.cl"))
        verify { session.cerrarSesion() }
        coVerify(exactly = 0) { dao.obtenerUsuario(any()) }
    }

    @Test
    fun errorAlConsultarPerfilUsaLaCopiaLocal() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        coEvery { users.miPerfil() } throws IOException("sin conexión")
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns usuarioEntity()

        assertEquals("ana@demo.cl", repository.obtenerUsuarioPorEmail(" ANA@DEMO.CL ")?.email)
        coVerify { dao.obtenerUsuario("ana@demo.cl") }
    }

    @Test
    fun actualizacionRemotaDePerfilSincronizaLosDatosLocales() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        every { PasswordHasher.crearSalt() } returns "salt-new"
        val anterior = usuarioEntity()
        val respuesta = usuarioDto().copy(nombre = "Ana María")
        coEvery { users.actualizarPerfil(any()) } returns respuesta
        coEvery { dao.obtenerUsuario("ana@demo.cl") } returns null andThen anterior

        val actual = repository.actualizarPerfil(
            Usuario("Ana María", "ana@demo.cl", "Chocolatería", rol = "INSTRUCTOR")
        )

        assertEquals("Ana María", actual.nombre)
        coVerify { users.actualizarPerfil(PerfilRequest("Ana María", "Chocolatería", null, null)) }
        coVerify(exactly = 2) { dao.guardarUsuario(any()) }
    }

    @Test
    fun metodosDeAdministracionYRecuperacionDeleganDatosNormalizados() = runBlocking {
        val dto = usuarioDto()
        coEvery { users.listarUsuariosAdmin() } returns listOf(dto)
        coEvery { users.cambiarRol(7, any()) } returns dto.copy(rol = "ADMINISTRADOR")
        coEvery { users.solicitarRecuperacion(any()) } returns RecuperarResponse("Enviado", "123456")
        coEvery { users.restablecerPassword(any()) } returns MensajeResponse("Clave cambiada")

        assertEquals(listOf(dto), repository.listarUsuariosAdmin())
        assertEquals("ADMINISTRADOR", repository.cambiarRolUsuario(7, "ADMINISTRADOR").rol)
        repository.eliminarUsuarioAdmin(7)
        assertEquals("Enviado", repository.solicitarRecuperacion(" ANA@DEMO.CL ").mensaje)
        assertEquals("Clave cambiada", repository.restablecerPassword(" ANA@DEMO.CL ", "123456", "nueva"))

        coVerify { users.cambiarRol(7, match { it.rol == "ADMINISTRADOR" }) }
        coVerify { users.eliminarUsuario(7) }
        coVerify { users.solicitarRecuperacion(match { it.email == "ana@demo.cl" }) }
        coVerify { users.restablecerPassword(match { it.email == "ana@demo.cl" && it.codigo == "123456" }) }
    }

    @Test
    fun metodosDeCursosDeleganActualizacionYEliminacion() = runBlocking {
        val request = CursoRequest("Chocolate", "Pastelería", "Descripción", "Inicial", 2, "pasteleria")
        val dto = CursoDto(3, request.titulo, request.categoria, request.descripcion, request.nivel, 2, "pasteleria", "ana@demo.cl")
        coEvery { catalog.actualizarCurso(3, request) } returns dto

        assertEquals("Chocolate", repository.actualizarCurso(3, request).titulo)
        repository.eliminarCurso(3)

        coVerify { catalog.actualizarCurso(3, request) }
        coVerify { catalog.eliminarCurso(3) }
    }

    @Test
    fun metodosDeSolicitudesProductoDeleganLosDatos() = runBlocking {
        val request = SolicitudProductoRequest("Ana", "ana@demo.cl", null, "Pastelería", "Moldes", null, 12000)
        val dto = solicitud()
        coEvery { catalog.enviarSolicitudProducto(request) } returns dto
        coEvery { catalog.solicitudesProductoAdmin() } returns listOf(dto)
        coEvery { catalog.actualizarEstadoSolicitud(2, any()) } returns dto.copy(estado = "ACEPTADA")

        assertEquals(dto, repository.enviarSolicitudProducto(request))
        assertEquals(listOf(dto), repository.listarSolicitudesProductoAdmin())
        assertEquals("ACEPTADA", repository.actualizarEstadoSolicitud(2, "ACEPTADA").estado)
        coVerify { catalog.actualizarEstadoSolicitud(2, EstadoSolicitudRequest("ACEPTADA")) }
    }

    @Test
    fun metodosDeComunidadDeleganPublicacionesReaccionesYComentarios() = runBlocking {
        val post = publicacion()
        coEvery { community.listarPublicaciones() } returns listOf(post)
        coEvery { community.darMeGusta(1) } returns post.copy(meGusta = true)
        coEvery { community.quitarMeGusta(1) } returns post.copy(meGusta = false)
        coEvery { community.comentar(1, any()) } returns post

        assertEquals(listOf(post), repository.listarPublicacionesComunidad())
        assertTrue(repository.reaccionarPublicacion(1, false).meGusta)
        assertFalse(repository.reaccionarPublicacion(1, true).meGusta)
        assertEquals(post, repository.comentarPublicacion(1, "Ana", "¡Gracias!"))
        coVerify { community.comentar(1, match { it.nombreAutor == "Ana" && it.contenido == "¡Gracias!" }) }
    }

    @Test
    fun publicarFotoValidaMimeYSubeLaImagen() = runBlocking {
        val resolver = mockk<ContentResolver>()
        val uri = mockk<Uri>()
        every { resolver.getType(uri) } returns "image/PNG"
        every { resolver.openInputStream(uri) } returns ByteArrayInputStream(byteArrayOf(1, 2, 3))
        coEvery { community.publicar(any(), any(), any(), any(), any()) } returns publicacion()

        val post = repository.publicarEnComunidad(resolver, uri, 3, "Chocolate", "Ana", null)

        assertEquals(1L, post.id)
    }

    @Test
    fun publicarFotoRechazaFormatoNoAdmitido() = runBlocking {
        val resolver = mockk<ContentResolver>()
        val uri = mockk<Uri>()
        every { resolver.getType(uri) } returns "application/pdf"

        val error = assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.publicarEnComunidad(resolver, uri, 3, "Curso", "Ana", "Hola") }
        }

        assertEquals("Elige una foto JPG, PNG o WebP.", error.message)
        coVerify(exactly = 0) { community.publicar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun publicarFotoRechazaStreamNuloYPesoExcesivo() = runBlocking {
        val resolver = mockk<ContentResolver>()
        val uri = mockk<Uri>()
        every { resolver.getType(uri) } returns null
        every { resolver.openInputStream(uri) } returns null
        assertThrows(IOException::class.java) {
            runBlocking { repository.publicarEnComunidad(resolver, uri, 3, "Curso", "Ana", null) }
        }

        every { resolver.getType(uri) } returns "image/jpeg"
        every { resolver.openInputStream(uri) } returns ByteArrayInputStream(ByteArray(8 * 1024 * 1024 + 1))
        val error = assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.publicarEnComunidad(resolver, uri, 3, "Curso", "Ana", null) }
        }
        assertEquals("La foto debe pesar menos de 8 MB.", error.message)
    }

    @Test
    fun descargaFotoAceptaUrlCompletaYConstruyeLaUrlDelServicio() = runBlocking {
        coEvery { community.descargarFoto(any()) } returnsMany listOf(
            byteArrayOf(4, 5).toResponseBody(), byteArrayOf(6, 7).toResponseBody()
        )

        assertArrayEquals(byteArrayOf(4, 5), repository.descargarFotoComunidad("https://cdn.test/foto.jpg"))
        assertArrayEquals(byteArrayOf(6, 7), repository.descargarFotoComunidad("/api/results/photo.jpg"))
        coVerify { community.descargarFoto("https://cdn.test/foto.jpg") }
        coVerify {
            community.descargarFoto("${BuildConfig.BACKEND_HOST.trimEnd('/')}:8085/api/results/photo.jpg")
        }

    @Test
    fun sincronizaInscripcionesYProgresoRemotosConRoom() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        coEvery { dao.obtenerInscripciones("ana@demo.cl") } returns emptyList() andThen listOf(InscripcionEntity("ana@demo.cl", 8))
        coEvery { dao.obtenerClasesCompletadas("ana@demo.cl") } returns emptyList() andThen listOf(ClaseCompletadaEntity("ana@demo.cl", 8, 2))
        coEvery { dao.obtenerFotosResultado("ana@demo.cl") } returns listOf(FotoResultadoEntity("ana@demo.cl", 8, "local.jpg"))
        coEvery { enrollments.misInscripciones() } returns listOf(InscripcionDto(1, 8, "2026-12-01"))
        coEvery { progress.miProgreso() } returns listOf(ClaseProgresoDto(8, 2, "2026-12-01"))

        val datos = repository.cargarDatosCursos(" ANA@DEMO.CL ")

        assertEquals(setOf(8), datos.cursosInscritos)
        assertEquals(setOf(2), datos.clasesCompletadas[8])
        assertEquals("local.jpg", datos.fotosResultado[8])
        coVerify { dao.insertarInscripcion(InscripcionEntity("ana@demo.cl", 8)) }
        coVerify { dao.guardarClaseCompletada(ClaseCompletadaEntity("ana@demo.cl", 8, 2)) }
    }

    @Test
    fun suscribeYGuardaProgresoEnElServidorCuandoHayToken() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        coEvery { enrollments.inscribir(5) } returns InscripcionDto(1, 5, "2026-12-01")
        coEvery { progress.marcarClase(any(), any(), any()) } returns emptyList()

        repository.inscribirCurso(" ANA@DEMO.CL ", 5)
        repository.guardarProgresoClase(" ANA@DEMO.CL ", 5, 2, true)
        repository.guardarProgresoClase(" ANA@DEMO.CL ", 5, 2, false)

        coVerify { enrollments.inscribir(5) }
        coVerify { progress.marcarClase(5, 2, CompletarClaseRequest(true)) }
        coVerify { progress.marcarClase(5, 2, CompletarClaseRequest(false)) }
    }

    @Test
    fun guardarFotoResultadoNotificaAlServidorPeroToleraSuFalla() = runBlocking {
        every { session.obtenerToken() } returns "jwt"
        coEvery { results.guardarResultado(any()) } returns ResultadoDto(1, 5, "nota", true, "2026-12-01")

        repository.guardarFotoResultado(" ANA@DEMO.CL ", 5, "foto.jpg")

        coVerify { dao.guardarFotoResultado(FotoResultadoEntity("ana@demo.cl", 5, "foto.jpg")) }
        coVerify { results.guardarResultado(ResultadoRequest(5, "Fotografía guardada en este dispositivo.", true)) }

        coEvery { results.guardarResultado(any()) } throws IOException("sin conexión")
        repository.guardarFotoResultado("ana@demo.cl", 5, "otra.jpg")
        coVerify(exactly = 1) { dao.guardarFotoResultado(FotoResultadoEntity("ana@demo.cl", 5, "otra.jpg")) }
    }
}}
