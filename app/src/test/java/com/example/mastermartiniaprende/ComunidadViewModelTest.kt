
package com.example.mastermartiniaprende

import android.content.ContentResolver
import android.net.Uri
import com.example.mastermartiniaprende.network.ComentarioComunidadDto
import com.example.mastermartiniaprende.network.PublicacionComunidadDto
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.viewmodel.ComunidadViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ComunidadViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppRepository>()

    private fun publicacion(
        meGusta: Boolean = false,
        comentarios: List<ComentarioComunidadDto> = emptyList()
    ) = PublicacionComunidadDto(
        id = 10L,
        nombreAutor = "Ana",
        usuarioEmail = "ana@demo.cl",
        cursoId = 1,
        cursoTitulo = "Chocolate brillante",
        mensaje = "Mi preparación",
        imagenUrl = "/api/results/photo.jpg",
        cantidadMeGusta = 2,
        meGusta = meGusta,
        creadaEn = "2026-12-01",
        comentarios = comentarios
    )

    @Test
    fun iniciaConPublicacionesVacias() {
        val vm = ComunidadViewModel(repository)

        assertTrue(vm.publicaciones.value.isEmpty())
        assertFalse(vm.cargando.value)
        assertFalse(vm.publicando.value)
        assertFalse(vm.comentando.value)
        assertEquals("", vm.mensaje.value)
    }

    @Test
    fun cargaPublicacionesCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.listarPublicacionesComunidad()
            } returns listOf(publicacion())

            val vm = ComunidadViewModel(repository)

            vm.cargarPublicaciones()
            advanceUntilIdle()

            assertEquals(1, vm.publicaciones.value.size)
            assertEquals("Ana", vm.publicaciones.value[0].nombreAutor)
            assertFalse(vm.cargando.value)
            assertEquals("", vm.mensaje.value)
        }

    @Test
    fun errorAlCargarPublicacionesMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.listarPublicacionesComunidad()
            } throws RuntimeException("Error")

            val vm = ComunidadViewModel(repository)

            vm.cargarPublicaciones()
            advanceUntilIdle()

            assertTrue(vm.publicaciones.value.isEmpty())
            assertTrue(vm.mensaje.value.contains("No se pudo cargar"))
            assertFalse(vm.cargando.value)
        }

    @Test
    fun publicarCorrectamenteAgregaLaPublicacion() =
        runTest(mainDispatcherRule.dispatcher) {

            val nueva = publicacion()
            val resolver = mockk<ContentResolver>()
            val uri = mockk<Uri>()

            coEvery {
                repository.publicarEnComunidad(
                    resolver, uri, 1, "Chocolate",
                    "Ana", "Resultado"
                )
            } returns nueva

            val vm = ComunidadViewModel(repository)
            var callbackEjecutado = false

            vm.publicar(
                resolver,
                uri,
                1,
                "Chocolate",
                "Ana",
                "Resultado"
            ) {
                callbackEjecutado = true
            }

            advanceUntilIdle()

            assertEquals(1, vm.publicaciones.value.size)
            assertEquals("Ana", vm.publicaciones.value[0].nombreAutor)
            assertTrue(callbackEjecutado)
            assertTrue(vm.mensaje.value.contains("compartió"))
            assertFalse(vm.publicando.value)
        }

    @Test
    fun errorAlPublicarMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            val resolver = mockk<ContentResolver>()
            val uri = mockk<Uri>()

            coEvery {
                repository.publicarEnComunidad(
                    resolver, uri, 1, "Chocolate",
                    "Ana", "Resultado"
                )
            } throws IllegalArgumentException("Formato inválido")

            val vm = ComunidadViewModel(repository)

            vm.publicar(
                resolver, uri, 1,
                "Chocolate", "Ana", "Resultado"
            )

            advanceUntilIdle()

            assertEquals("Formato inválido", vm.mensaje.value)
            assertFalse(vm.publicando.value)
        }

    @Test
    fun cambiarMeGustaActualizaLaPublicacion() =
        runTest(mainDispatcherRule.dispatcher) {

            val original = publicacion(false)
            val actualizado = publicacion(true)

            coEvery {
                repository.listarPublicacionesComunidad()
            } returns listOf(original)

            coEvery {
                repository.reaccionarPublicacion(10L, false)
            } returns actualizado

            val vm = ComunidadViewModel(repository)

            vm.cargarPublicaciones()
            advanceUntilIdle()

            vm.cambiarMeGusta(original)
            advanceUntilIdle()

            assertTrue(vm.publicaciones.value[0].meGusta)
            coVerify {
                repository.reaccionarPublicacion(10L, false)
            }
        }

    @Test
    fun errorAlCambiarMeGustaMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            val original = publicacion()

            coEvery {
                repository.reaccionarPublicacion(10L, false)
            } throws RuntimeException()

            val vm = ComunidadViewModel(repository)

            vm.cambiarMeGusta(original)
            advanceUntilIdle()

            assertTrue(vm.mensaje.value.contains("No se pudo actualizar"))
        }

    @Test
    fun comentarPublicacionAgregaComentario() =
        runTest(mainDispatcherRule.dispatcher) {

            val original = publicacion()
            val comentario = ComentarioComunidadDto(
                id = 1L,
                nombreAutor = "Pedro",
                usuarioEmail = "pedro@demo.cl",
                contenido = "Excelente trabajo",
                creadoEn = "2026-12-01"
            )

            val actualizado = publicacion(
                comentarios = listOf(comentario)
            )

            coEvery {
                repository.listarPublicacionesComunidad()
            } returns listOf(original)

            coEvery {
                repository.comentarPublicacion(
                    10L, "Pedro", "Excelente trabajo"
                )
            } returns actualizado

            val vm = ComunidadViewModel(repository)

            vm.cargarPublicaciones()
            advanceUntilIdle()

            vm.comentar(original, "Pedro", " Excelente trabajo ")
            advanceUntilIdle()

            assertEquals(1, vm.publicaciones.value[0].comentarios.size)
            assertEquals(
                "Comentario publicado.",
                vm.mensajeComentario.value
            )

            coVerify {
                repository.comentarPublicacion(
                    10L, "Pedro", "Excelente trabajo"
                )
            }
        }

    @Test
    fun comentarioVacioNoSeEnvia() =
        runTest(mainDispatcherRule.dispatcher) {

            val vm = ComunidadViewModel(repository)

            vm.comentar(publicacion(), "Ana", "   ")
            advanceUntilIdle()

            assertEquals("", vm.mensajeComentario.value)

            coVerify(exactly = 0) {
                repository.comentarPublicacion(any(), any(), any())
            }
        }

    @Test
    fun errorAlComentarMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            val original = publicacion()

            coEvery {
                repository.comentarPublicacion(
                    10L, "Ana", "Comentario"
                )
            } throws RuntimeException()

            val vm = ComunidadViewModel(repository)

            vm.comentar(original, "Ana", "Comentario")
            advanceUntilIdle()

            assertEquals(
                "No se pudo publicar el comentario. Inténtalo nuevamente.",
                vm.mensajeComentario.value
            )

            assertFalse(vm.comentando.value)
        }

    @Test
    fun limpiarMensajeComentarioEliminaElError() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.comentarPublicacion(
                    10L, "Ana", "Comentario"
                )
            } throws RuntimeException()

            val vm = ComunidadViewModel(repository)

            vm.comentar(publicacion(), "Ana", "Comentario")
            advanceUntilIdle()

            assertTrue(vm.mensajeComentario.value.isNotBlank())

            vm.limpiarMensajeComentario()

            assertEquals("", vm.mensajeComentario.value)
        }
}
