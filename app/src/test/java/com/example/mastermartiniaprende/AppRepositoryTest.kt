
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.data.local.AppDao
import com.example.mastermartiniaprende.data.local.ClaseCompletadaEntity
import com.example.mastermartiniaprende.data.local.FotoResultadoEntity
import com.example.mastermartiniaprende.data.local.InscripcionEntity
import com.example.mastermartiniaprende.data.local.SessionManager
import com.example.mastermartiniaprende.data.local.UsuarioEntity
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.network.ApiClients
import com.example.mastermartiniaprende.network.CatalogoApi
import com.example.mastermartiniaprende.network.CursoDto
import com.example.mastermartiniaprende.network.CursoRequest
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.repository.CursoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AppRepositoryTest {

    private lateinit var dao: AppDao
    private lateinit var api: ApiClients
    private lateinit var catalogoApi: CatalogoApi
    private lateinit var session: SessionManager
    private lateinit var repository: AppRepository

    @Before
    fun preparar() {
        dao = mockk(relaxed = true)
        api = mockk()
        catalogoApi = mockk()
        session = mockk()

        every { api.catalogo } returns catalogoApi
        every { session.obtenerToken() } returns null

        repository = AppRepository(dao, api, session)
    }

    @Test
    fun obtenerCursosSinTokenDevuelveCatalogoLocal() = runBlocking {
        val resultado = repository.obtenerCursos()

        assertEquals(CursoRepository.obtenerCursos(), resultado)

        coVerify(exactly = 0) {
            catalogoApi.listarCursos()
        }
    }

    @Test
    fun obtenerCursosConTokenDevuelveDatosDelServidor() = runBlocking {
        every { session.obtenerToken() } returns "token-demo"

        val remoto = listOf(
            CursoDto(
                10,
                "Chocolate avanzado",
                "Chocolatería",
                "Curso avanzado",
                "Intermedio",
                5,
                null,
                "instructor@demo.cl"
            )
        )

        coEvery { catalogoApi.listarCursos() } returns remoto

        val resultado = repository.obtenerCursos()

        assertEquals(1, resultado.size)
        assertEquals("Chocolate avanzado", resultado[0].titulo)
        assertEquals(10, resultado[0].id)
    }

    @Test
    fun guardarCursoEnvíaRequestYMapeaRespuestaDelServidor() = runBlocking {
        val request = CursoRequest(
            titulo = "Decoración de tortas",
            categoria = "Pastelería",
            descripcion = "Aprende decoración profesional",
            nivel = "Intermedio",
            cantidadClases = 5,
            imagenKey = "pasteleria"
        )
        val dto = CursoDto(10, request.titulo, request.categoria, request.descripcion,
            request.nivel, request.cantidadClases, request.imagenKey, "instructor@demo.cl")
        coEvery { catalogoApi.crearCurso(request) } returns dto

        val resultado = repository.guardarCurso(request)

        assertEquals(10, resultado.id)
        assertEquals(request.titulo, resultado.titulo)
        assertEquals("instructor@demo.cl", resultado.instructorEmail)
        coVerify(exactly = 1) { catalogoApi.crearCurso(request) }
    }

    @Test
    fun obtenerCursosUsaCatalogoLocalSiServidorFalla() = runBlocking {
        every { session.obtenerToken() } returns "token-demo"

        coEvery {
            catalogoApi.listarCursos()
        } throws RuntimeException("Servidor no disponible")

        val resultado = repository.obtenerCursos()

        assertEquals(CursoRepository.obtenerCursos(), resultado)
    }

    @Test
    fun cargarDatosCursosConvierteDatosLocales() = runBlocking {
        coEvery {
            dao.obtenerInscripciones("ana@demo.cl")
        } returns listOf(
            InscripcionEntity("ana@demo.cl", 1),
            InscripcionEntity("ana@demo.cl", 2)
        )

        coEvery {
            dao.obtenerClasesCompletadas("ana@demo.cl")
        } returns listOf(
            ClaseCompletadaEntity("ana@demo.cl", 1, 1),
            ClaseCompletadaEntity("ana@demo.cl", 1, 2),
            ClaseCompletadaEntity("ana@demo.cl", 2, 1)
        )

        coEvery {
            dao.obtenerFotosResultado("ana@demo.cl")
        } returns listOf(
            FotoResultadoEntity("ana@demo.cl", 1, "foto.jpg")
        )

        val resultado = repository.cargarDatosCursos(" ANA@DEMO.CL ")

        assertEquals(setOf(1, 2), resultado.cursosInscritos)
        assertEquals(setOf(1, 2), resultado.clasesCompletadas[1])
        assertEquals(setOf(1), resultado.clasesCompletadas[2])
        assertEquals("foto.jpg", resultado.fotosResultado[1])
    }

    @Test
    fun inscribirCursoNormalizaCorreoYGuardaLocalmente() = runBlocking {
        repository.inscribirCurso(" ANA@DEMO.CL ", 5)

        coVerify {
            dao.insertarInscripcion(
                InscripcionEntity("ana@demo.cl", 5)
            )
        }

        verify {
            session.obtenerToken()
        }
    }

    @Test
    fun guardarProgresoCompletadoInsertaLaClase() = runBlocking {
        repository.guardarProgresoClase(
            " ANA@DEMO.CL ", 2, 3, true
        )

        coVerify {
            dao.guardarClaseCompletada(
                ClaseCompletadaEntity("ana@demo.cl", 2, 3)
            )
        }

        coVerify(exactly = 0) {
            dao.eliminarClaseCompletada(any(), any(), any())
        }
    }

    @Test
    fun quitarProgresoEliminaLaClase() = runBlocking {
        repository.guardarProgresoClase(
            "ANA@DEMO.CL", 2, 3, false
        )

        coVerify {
            dao.eliminarClaseCompletada(
                "ana@demo.cl", 2, 3
            )
        }

        coVerify(exactly = 0) {
            dao.guardarClaseCompletada(any())
        }
    }

    @Test
    fun guardarFotoResultadoNormalizaCorreo() = runBlocking {
        repository.guardarFotoResultado(
            " ANA@DEMO.CL ", 1, "resultado.jpg"
        )

        coVerify {
            dao.guardarFotoResultado(
                FotoResultadoEntity(
                    "ana@demo.cl", 1, "resultado.jpg"
                )
            )
        }
    }

    @Test
    fun actualizarPerfilSinTokenGuardaDatosLocales() = runBlocking {
        val anterior = UsuarioEntity(
            email = "ana@demo.cl",
            nombre = "Ana",
            tipoNegocio = "Pastelería",
            passwordHash = "hash-demo",
            passwordSalt = "salt-demo",
            rol = "APRENDIZ"
        )

        coEvery {
            dao.obtenerUsuario("ana@demo.cl")
        } returns anterior

        val usuario = Usuario(
            nombre = "Ana María",
            email = "ana@demo.cl",
            tipoNegocio = "Chocolatería",
            rol = "APRENDIZ"
        )

        val resultado = repository.actualizarPerfil(usuario)

        assertEquals("Ana María", resultado.nombre)
        assertEquals("Chocolatería", resultado.tipoNegocio)

        coVerify {
            dao.guardarUsuario(
                match {
                    it.nombre == "Ana María" &&
                            it.tipoNegocio == "Chocolatería" &&
                            it.passwordHash == "hash-demo"
                }
            )
        }
    }

    @Test
    fun inscribirCursoNoInvocaServidorSinToken() = runBlocking {
        repository.inscribirCurso("ana@demo.cl", 3)

        coVerify(exactly = 1) {
            dao.insertarInscripcion(any())
        }

        coVerify(exactly = 0) {
            api.inscripciones
        }
    }
}
