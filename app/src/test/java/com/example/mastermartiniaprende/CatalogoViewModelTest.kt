
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.repository.DatosUsuarioCursos
import com.example.mastermartiniaprende.viewmodel.CatalogoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import retrofit2.HttpException
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import com.example.mastermartiniaprende.network.CursoRequest

class CatalogoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppRepository>()

    private val cursos = listOf(
        Curso(
            id = 1,
            titulo = "Chocolate brillante",
            categoria = "Chocolatería",
            descripcion = "Curso de chocolate",
            nivel = "Inicial",
            cantidadClases = 2,
            instructorEmail = "instructor@demo.cl"
        ),
        Curso(
            id = 2,
            titulo = "Pastelería de vitrina",
            categoria = "Pastelería",
            descripcion = "Curso de pastelería",
            nivel = "Inicial",
            cantidadClases = 4,
            instructorEmail = "otro@demo.cl"
        )
    )

    @Test
    fun iniciaConLosCursosLocales() {
        val vm = CatalogoViewModel(repository)

        assertEquals(5, vm.cursos.value.size)
        assertEquals("EMPRENDEDOR", vm.rolUsuario.value)
        assertFalse(vm.administrandoCursos.value)
    }

    @Test
    fun instructorSoloGestionaSusCursos() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("instructor@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario(
                " INSTRUCTOR@DEMO.CL ",
                " instructor "
            ) {}

            advanceUntilIdle()

            assertEquals("INSTRUCTOR", vm.rolUsuario.value)
            assertTrue(vm.administrandoCursos.value)

            assertEquals(
                listOf(1),
                vm.cursosGestionables().map { it.id }
            )

            coVerify {
                repository.cargarDatosCursos("instructor@demo.cl")
            }
        }

    @Test
    fun administradorPuedeGestionarTodosLosCursos() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("admin@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("admin@demo.cl", "ADMINISTRADOR") {}

            advanceUntilIdle()

            assertEquals(
                2,
                vm.cursosGestionables().size
            )

            assertTrue(vm.administrandoCursos.value)
        }

    @Test
    fun cargarUsuarioRecuperaInscripcionesYProgreso() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                cursosInscritos = setOf(2),
                clasesCompletadas = mapOf(
                    1 to setOf(1, 2),
                    2 to setOf(1)
                ),
                fotosResultado = emptyMap()
            )

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl") {}

            advanceUntilIdle()

            assertTrue(vm.estaInscrito(2))
            assertFalse(vm.estaInscrito(1))

            assertEquals(2, vm.cantidadClasesCompletadas(cursos[0]))
            assertEquals(100, vm.progresoCurso(cursos[0]))

            assertEquals(1, vm.cantidadClasesCompletadas(cursos[1]))
            assertEquals(25, vm.progresoCurso(cursos[1]))

            assertEquals(
                listOf(1),
                vm.obtenerCursosCompletados().map { it.id }
            )
        }

    @Test
    fun obtenerCursoPorIdEncuentraElCurso() {
        val vm = CatalogoViewModel(repository)

        assertEquals(
            "Chocolate brillante",
            vm.obtenerCursoPorId(1)?.titulo
        )

        assertNull(vm.obtenerCursoPorId(999))
    }

    @Test
    fun cerrarSesionLimpiaLosDatos() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                setOf(1), mapOf(1 to setOf(1)), emptyMap()
            )

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl", "INSTRUCTOR") {}
            advanceUntilIdle()

            vm.cerrarSesion()

            assertFalse(vm.administrandoCursos.value)
            assertEquals("EMPRENDEDOR", vm.rolUsuario.value)
            assertFalse(vm.estaInscrito(1))
            assertEquals("", vm.mensaje.value)
        }

    @Test
    fun alternarClaseCompletadaActualizaElEstado() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            coEvery {
                repository.guardarProgresoClase(any(), any(), any(), any())
            } returns Unit

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl") {}
            advanceUntilIdle()

            vm.alternarClaseCompletada(1, 1)

            assertTrue(vm.estaClaseCompletada(1, 1))

            advanceUntilIdle()

            vm.alternarClaseCompletada(1, 1)

            assertFalse(vm.estaClaseCompletada(1, 1))

            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.guardarProgresoClase(
                    "ana@demo.cl", 1, 1, true
                )
            }

            coVerify(exactly = 1) {
                repository.guardarProgresoClase(
                    "ana@demo.cl", 1, 1, false
                )
            }
        }

    @Test
    fun inscribirCursoActualizaLaListaDelEstudiante() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            coEvery {
                repository.inscribirCurso(any(), any())
            } returns Unit

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl") {}
            advanceUntilIdle()

            vm.inscribirCurso(1)

            assertTrue(vm.estaInscrito(1))
            assertEquals(1, vm.obtenerMisCursos().size)

            advanceUntilIdle()

            coVerify {
                repository.inscribirCurso("ana@demo.cl", 1)
            }
        }

    @Test
    fun falloAlCargarDatosMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } throws RuntimeException("Error de conexión")

            val vm = CatalogoViewModel(repository)
            var finalizo = false

            vm.cargarUsuario("ana@demo.cl") {
                finalizo = true
            }

            advanceUntilIdle()

            assertTrue(finalizo)
            assertEquals(
                "No se pudieron cargar tus cursos guardados.",
                vm.mensaje.value
            )
        }


    private fun viewModelComoInstructor(): CatalogoViewModel {
        coEvery { repository.obtenerCursos() } returns cursos
        coEvery { repository.cargarDatosCursos("instructor@demo.cl") } returns
            DatosUsuarioCursos(emptySet(), emptyMap(), emptyMap())
        return CatalogoViewModel(repository).also { vm ->
            vm.cargarUsuario("instructor@demo.cl", "INSTRUCTOR") {}
        }
    }

    private val nuevoRequest = CursoRequest(
        titulo = "Decoración de tortas",
        categoria = "Pastelería",
        descripcion = "Aprende decoración profesional",
        nivel = "Intermedio",
        cantidadClases = 5,
        imagenKey = null
    )

    @Test
    fun refrescarCatalogoActualizaLosCursos() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            val vm = CatalogoViewModel(repository)

            vm.refrescarCatalogo()
            advanceUntilIdle()

            assertEquals(cursos, vm.cursos.value)
            assertEquals("", vm.mensaje.value)
        }

    @Test
    fun errorAlRefrescarCatalogoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } throws RuntimeException("Error")

            val vm = CatalogoViewModel(repository)

            vm.refrescarCatalogo()
            advanceUntilIdle()

            assertEquals(
                "No se pudo actualizar el catálogo desde el servidor.",
                vm.mensaje.value
            )
        }

    @Test
    fun crearCursoAgregaCursoAlCatalogo() =
        runTest(mainDispatcherRule.dispatcher) {

            val nuevoCurso = Curso(
                id = 10,
                titulo = "Decoración de tortas",
                categoria = "Pastelería",
                descripcion = "Aprende decoración profesional",
                nivel = "Intermedio",
                cantidadClases = 5
            )

            coEvery {
                repository.guardarCurso(nuevoRequest)
            } returns nuevoCurso

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            val cantidadAnterior = vm.cursos.value.size

            var guardado = false

            vm.crearCurso(nuevoRequest) {
                guardado = it
            }

            advanceUntilIdle()

            assertTrue(guardado)
            assertEquals(cantidadAnterior + 1, vm.cursos.value.size)
            assertEquals(nuevoCurso, vm.cursos.value.last())
            assertEquals("Curso creado en el catálogo.", vm.mensaje.value)
            assertFalse(vm.creandoCurso.value)
        }

    @Test
    fun administradorTambienPuedeCrearCurso() =
        runTest(mainDispatcherRule.dispatcher) {
            val curso = Curso(10, "Decoración de tortas", "Pastelería",
                "Aprende decoración profesional", "Intermedio", 5)
            coEvery { repository.obtenerCursos() } returns cursos
            coEvery { repository.cargarDatosCursos("admin@demo.cl") } returns
                DatosUsuarioCursos(emptySet(), emptyMap(), emptyMap())
            coEvery { repository.guardarCurso(nuevoRequest) } returns curso

            val vm = CatalogoViewModel(repository)
            vm.cargarUsuario("admin@demo.cl", "ADMINISTRADOR") {}
            advanceUntilIdle()
            var guardado = false

            vm.crearCurso(nuevoRequest) { guardado = it }
            advanceUntilIdle()

            assertTrue(guardado)
            assertEquals(curso, vm.cursos.value.last())
        }

    @Test
    fun aprendizYEmprendedorNoPuedenCrearCursos() =
        runTest(mainDispatcherRule.dispatcher) {
            val roles = listOf(
                "aprendiz@demo.cl" to "APRENDIZ",
                "emprendedor@demo.cl" to "EMPRENDEDOR"
            )

            roles.forEach { (email, rol) ->
                coEvery { repository.obtenerCursos() } returns cursos
                coEvery { repository.cargarDatosCursos(email) } returns
                    DatosUsuarioCursos(emptySet(), emptyMap(), emptyMap())
                val vm = CatalogoViewModel(repository)
                vm.cargarUsuario(email, rol) {}
                advanceUntilIdle()
                var guardado: Boolean? = null

                vm.crearCurso(nuevoRequest) { guardado = it }

                assertEquals(false, guardado)
                assertEquals(
                    "Solo instructores y administradores pueden gestionar cursos.",
                    vm.mensaje.value
                )
            }

            coVerify(exactly = 0) { repository.guardarCurso(any()) }
        }

    @Test
    fun errorAlCrearCursoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.guardarCurso(nuevoRequest)
            } throws RuntimeException("Error")

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var guardado = true

            vm.crearCurso(nuevoRequest) {
                guardado = it
            }

            advanceUntilIdle()

            assertFalse(guardado)
            assertFalse(vm.creandoCurso.value)
            assertTrue(vm.mensaje.value.contains("No se pudo crear"))
        }

    @Test
    fun error403DelCatalogoSeMuestraAlInstructor() =
        runTest(mainDispatcherRule.dispatcher) {
            val errorHttp = mockk<HttpException>()
            every { errorHttp.code() } returns 403
            coEvery { repository.guardarCurso(nuevoRequest) } throws errorHttp
            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var guardado = true

            vm.crearCurso(nuevoRequest) { guardado = it }
            advanceUntilIdle()

            assertFalse(guardado)
            assertFalse(vm.creandoCurso.value)
            assertEquals(
                "El servidor no autorizó crear el curso. Inicia sesión con una cuenta de instructor o administrador.",
                vm.mensaje.value
            )
        }

    @Test
    fun actualizarCursoModificaElCatalogo() =
        runTest(mainDispatcherRule.dispatcher) {

            val actualizado = cursos[0].copy(
                titulo = "Chocolate avanzado"
            )

            coEvery {
                repository.actualizarCurso(1, nuevoRequest)
            } returns actualizado

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var guardado = false

            vm.actualizarCurso(1, nuevoRequest) {
                guardado = it
            }

            advanceUntilIdle()

            assertTrue(guardado)
            assertEquals(
                "Chocolate avanzado",
                vm.obtenerCursoPorId(1)?.titulo
            )
            assertEquals("Curso actualizado.", vm.mensaje.value)
        }

    @Test
    fun errorAlActualizarCursoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.actualizarCurso(1, nuevoRequest)
            } throws RuntimeException("Error")

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var guardado = true

            vm.actualizarCurso(1, nuevoRequest) {
                guardado = it
            }

            advanceUntilIdle()

            assertFalse(guardado)
            assertEquals("No se pudo actualizar el curso.", vm.mensaje.value)
        }

    @Test
    fun eliminarCursoLoRetiraDelCatalogo() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.eliminarCurso(1)
            } returns Unit

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var eliminado = false

            vm.eliminarCurso(1) {
                eliminado = it
            }

            advanceUntilIdle()

            assertTrue(eliminado)
            assertNull(vm.obtenerCursoPorId(1))
            assertEquals(1, vm.cursos.value.size)
        }

    @Test
    fun errorAlEliminarCursoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.eliminarCurso(1)
            } throws RuntimeException("Error")

            val vm = viewModelComoInstructor()
            advanceUntilIdle()
            var eliminado = true

            vm.eliminarCurso(1) {
                eliminado = it
            }

            advanceUntilIdle()

            assertFalse(eliminado)
            assertEquals(2, vm.cursos.value.size)
            assertEquals(
                "No se pudo retirar el curso.",
                vm.mensaje.value
            )
        }

    @Test
    fun guardarFotoSinSesionRechazaOperacion() =
        runTest(mainDispatcherRule.dispatcher) {

            val vm = CatalogoViewModel(repository)
            var guardado = true

            vm.guardarFotoResultado(
                1,
                "foto.jpg"
            ) {
                guardado = it
            }

            assertFalse(guardado)
            assertEquals(
                "Inicia sesión para guardar tu fotografía.",
                vm.mensaje.value
            )
        }

    @Test
    fun guardarFotoCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            coEvery {
                repository.guardarFotoResultado(
                    "ana@demo.cl", 1, "foto.jpg"
                )
            } returns Unit

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl") {}
            advanceUntilIdle()

            var guardado = false

            vm.guardarFotoResultado(1, "foto.jpg") {
                guardado = it
            }

            advanceUntilIdle()

            assertTrue(guardado)
            assertEquals("foto.jpg", vm.obtenerFotoResultado(1))
            assertEquals(1, vm.obtenerCursosConFoto().size)
        }

    @Test
    fun errorAlGuardarFotoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.obtenerCursos()
            } returns cursos

            coEvery {
                repository.cargarDatosCursos("ana@demo.cl")
            } returns DatosUsuarioCursos(
                emptySet(), emptyMap(), emptyMap()
            )

            coEvery {
                repository.guardarFotoResultado(any(), any(), any())
            } throws RuntimeException("Error")

            val vm = CatalogoViewModel(repository)

            vm.cargarUsuario("ana@demo.cl") {}
            advanceUntilIdle()

            var guardado = true

            vm.guardarFotoResultado(1, "foto.jpg") {
                guardado = it
            }

            advanceUntilIdle()

            assertFalse(guardado)
            assertEquals(
                "No se pudo guardar la fotografía en el curso.",
                vm.mensaje.value
            )
            assertNull(vm.obtenerFotoResultado(1))
        }

}
