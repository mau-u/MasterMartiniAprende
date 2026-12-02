
package com.example.mastermartiniaprende

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mastermartiniaprende.data.local.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: AppDao

    @Before
    fun crearBaseDatos() {
        val contexto =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            contexto,
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        dao = database.appDao()
    }

    @After
    fun cerrarBaseDatos() {
        database.close()
    }

    private fun usuario(
        email: String = "ana@demo.cl",
        nombre: String = "Ana"
    ) = UsuarioEntity(
        email = email,
        nombre = nombre,
        tipoNegocio = "Pastelería",
        passwordHash = "hash-demo",
        passwordSalt = "salt-demo",
        rol = "APRENDIZ"
    )

    @Test
    fun insertarYConsultarUsuario() = runBlocking {
        val resultado = dao.insertarUsuario(usuario())

        val encontrado = dao.obtenerUsuario("ana@demo.cl")

        assertTrue(resultado != -1L)
        assertNotNull(encontrado)
        assertEquals("Ana", encontrado?.nombre)
        assertEquals("APRENDIZ", encontrado?.rol)
    }

    @Test
    fun guardarUsuarioActualizaSusDatos() = runBlocking {
        dao.guardarUsuario(usuario())

        dao.guardarUsuario(
            usuario(nombre = "Ana María")
        )

        val encontrado = dao.obtenerUsuario("ana@demo.cl")

        assertEquals("Ana María", encontrado?.nombre)
    }

    @Test
    fun insertarUsuarioDuplicadoNoCreaOtroRegistro() =
        runBlocking {
            dao.insertarUsuario(usuario())

            dao.insertarUsuario(
                usuario(nombre = "Otro nombre")
            )

            val encontrado = dao.obtenerUsuario("ana@demo.cl")

            assertNotNull(encontrado)
            assertEquals("Ana", encontrado?.nombre)
        }

    @Test
    fun insertarYConsultarInscripciones() = runBlocking {
        dao.insertarInscripcion(
            InscripcionEntity("ana@demo.cl", 1)
        )

        dao.insertarInscripcion(
            InscripcionEntity("ana@demo.cl", 2)
        )

        val inscripciones =
            dao.obtenerInscripciones("ana@demo.cl")

        assertEquals(2, inscripciones.size)
        assertTrue(inscripciones.any { it.cursoId == 1 })
        assertTrue(inscripciones.any { it.cursoId == 2 })
    }

    @Test
    fun inscripcionDuplicadaNoSeRepite() = runBlocking {
        val inscripcion =
            InscripcionEntity("ana@demo.cl", 1)

        dao.insertarInscripcion(inscripcion)
        dao.insertarInscripcion(inscripcion)

        val resultado =
            dao.obtenerInscripciones("ana@demo.cl")

        assertEquals(1, resultado.size)
    }

    @Test
    fun inscripcionesSeSeparanPorUsuario() = runBlocking {
        dao.insertarInscripcion(
            InscripcionEntity("ana@demo.cl", 1)
        )

        dao.insertarInscripcion(
            InscripcionEntity("pedro@demo.cl", 2)
        )

        val ana = dao.obtenerInscripciones("ana@demo.cl")
        val pedro = dao.obtenerInscripciones("pedro@demo.cl")

        assertEquals(1, ana.size)
        assertEquals(1, pedro.size)

        assertEquals(1, ana[0].cursoId)
        assertEquals(2, pedro[0].cursoId)
    }

    @Test
    fun guardarYConsultarClaseCompletada() = runBlocking {
        dao.guardarClaseCompletada(
            ClaseCompletadaEntity("ana@demo.cl", 1, 2)
        )

        val resultado =
            dao.obtenerClasesCompletadas("ana@demo.cl")

        assertEquals(1, resultado.size)
        assertEquals(2, resultado[0].numeroClase)
    }

    @Test
    fun guardarProgresoNoDuplicaClases() = runBlocking {
        val clase =
            ClaseCompletadaEntity("ana@demo.cl", 1, 2)

        dao.guardarClaseCompletada(clase)
        dao.guardarClaseCompletada(clase)

        val resultado =
            dao.obtenerClasesCompletadas("ana@demo.cl")

        assertEquals(1, resultado.size)
    }

    @Test
    fun eliminarClaseCompletadaFunciona() = runBlocking {
        dao.guardarClaseCompletada(
            ClaseCompletadaEntity("ana@demo.cl", 1, 2)
        )

        dao.eliminarClaseCompletada(
            "ana@demo.cl", 1, 2
        )

        val resultado =
            dao.obtenerClasesCompletadas("ana@demo.cl")

        assertTrue(resultado.isEmpty())
    }

    @Test
    fun eliminarClaseNoAfectaOtrosCursos() = runBlocking {
        dao.guardarClaseCompletada(
            ClaseCompletadaEntity("ana@demo.cl", 1, 1)
        )

        dao.guardarClaseCompletada(
            ClaseCompletadaEntity("ana@demo.cl", 2, 1)
        )

        dao.eliminarClaseCompletada(
            "ana@demo.cl", 1, 1
        )

        val resultado =
            dao.obtenerClasesCompletadas("ana@demo.cl")

        assertEquals(1, resultado.size)
        assertEquals(2, resultado[0].cursoId)
    }

    @Test
    fun guardarYConsultarFotoResultado() = runBlocking {
        dao.guardarFotoResultado(
            FotoResultadoEntity(
                "ana@demo.cl", 1, "foto.jpg"
            )
        )

        val fotos = dao.obtenerFotosResultado("ana@demo.cl")

        assertEquals(1, fotos.size)
        assertEquals("foto.jpg", fotos[0].rutaLocal)
    }

    @Test
    fun guardarNuevaFotoReemplazaLaAnteriorDelCurso() =
        runBlocking {
            dao.guardarFotoResultado(
                FotoResultadoEntity(
                    "ana@demo.cl", 1, "foto1.jpg"
                )
            )

            dao.guardarFotoResultado(
                FotoResultadoEntity(
                    "ana@demo.cl", 1, "foto2.jpg"
                )
            )

            val fotos = dao.obtenerFotosResultado("ana@demo.cl")

            assertEquals(1, fotos.size)
            assertEquals("foto2.jpg", fotos[0].rutaLocal)
        }

    @Test
    fun fotosSeSeparanPorUsuario() = runBlocking {
        dao.guardarFotoResultado(
            FotoResultadoEntity(
                "ana@demo.cl", 1, "ana.jpg"
            )
        )

        dao.guardarFotoResultado(
            FotoResultadoEntity(
                "pedro@demo.cl", 1, "pedro.jpg"
            )
        )

        val fotosAna = dao.obtenerFotosResultado("ana@demo.cl")
        val fotosPedro = dao.obtenerFotosResultado("pedro@demo.cl")

        assertEquals("ana.jpg", fotosAna[0].rutaLocal)
        assertEquals("pedro.jpg", fotosPedro[0].rutaLocal)
    }
}
