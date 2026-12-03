
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.network.UsuarioDto
import com.example.mastermartiniaprende.network.SolicitudProductoDto
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.viewmodel.AdminViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AdminViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppRepository>()

    private fun usuario(id: Long, nombre: String, rol: String) =
        UsuarioDto(id, nombre, "$nombre@demo.cl",
            "Pastelería", null, null, rol)

    private fun solicitud(id: Long, estado: String) =
        SolicitudProductoDto(
            id, "Ana", "ana@demo.cl", null, "Pastelería",
            "Chocolate", null, 7990, estado, "2026-12-01"
        )

    @Test
    fun iniciaConListasVacias() {
        val vm = AdminViewModel(repository)
        assertTrue(vm.usuarios.value.isEmpty())
        assertTrue(vm.solicitudes.value.isEmpty())
        assertFalse(vm.cargando.value)
    }

    @Test
    fun cargaUsuariosCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {
            val lista = listOf(
                usuario(1L, "Ana", "APRENDIZ"),
                usuario(2L, "Pedro", "INSTRUCTOR")
            )

            coEvery { repository.listarUsuariosAdmin() } returns lista

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            assertEquals(2, vm.usuarios.value.size)
            assertEquals("Ana", vm.usuarios.value[0].nombre)
            assertFalse(vm.cargando.value)
        }

    @Test
    fun errorAlCargarUsuariosMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery { repository.listarUsuariosAdmin() } throws RuntimeException()

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            assertTrue(vm.mensaje.value.isNotBlank())
            assertFalse(vm.cargando.value)
        }

    @Test
    fun cambiarRolActualizaUsuario() =
        runTest(mainDispatcherRule.dispatcher) {
            val original = usuario(1L, "Ana", "APRENDIZ")
            val actualizado = usuario(1L, "Ana", "INSTRUCTOR")

            coEvery { repository.listarUsuariosAdmin() } returns listOf(original)
            coEvery {
                repository.cambiarRolUsuario(1L, "INSTRUCTOR")
            } returns actualizado

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            vm.cambiarRol(original, "INSTRUCTOR")
            advanceUntilIdle()

            assertEquals("INSTRUCTOR", vm.usuarios.value[0].rol)
            assertTrue(vm.mensaje.value.contains("actualizó"))
        }

    @Test
    fun errorAlCambiarRolMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            val ana = usuario(1L, "Ana", "APRENDIZ")

            coEvery {
                repository.cambiarRolUsuario(1L, "INSTRUCTOR")
            } throws RuntimeException()

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            vm.cambiarRol(ana, "INSTRUCTOR")
            advanceUntilIdle()

            assertTrue(vm.mensaje.value.contains("No se pudo"))
        }

    @Test
    fun eliminarUsuarioLoRetiraDeLaLista() =
        runTest(mainDispatcherRule.dispatcher) {
            val ana = usuario(1L, "Ana", "APRENDIZ")
            val pedro = usuario(2L, "Pedro", "INSTRUCTOR")

            coEvery {
                repository.listarUsuariosAdmin()
            } returns listOf(ana, pedro)

            coEvery { repository.eliminarUsuarioAdmin(1L) } returns Unit

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            vm.eliminarUsuario(ana)
            advanceUntilIdle()

            assertEquals(1, vm.usuarios.value.size)
            assertEquals("Pedro", vm.usuarios.value[0].nombre)

            coVerify { repository.eliminarUsuarioAdmin(1L) }
        }

    @Test
    fun errorAlEliminarUsuarioMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            val ana = usuario(1L, "Ana", "APRENDIZ")

            coEvery { repository.listarUsuariosAdmin() } returns listOf(ana)
            coEvery {
                repository.eliminarUsuarioAdmin(1L)
            } throws RuntimeException()

            val vm = AdminViewModel(repository)
            vm.cargarUsuarios()
            advanceUntilIdle()

            vm.eliminarUsuario(ana)
            advanceUntilIdle()

            assertEquals(1, vm.usuarios.value.size)
            assertEquals("No se pudo eliminar la cuenta.", vm.mensaje.value)
        }

    @Test
    fun cargaSolicitudesCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.listarSolicitudesProductoAdmin()
            } returns listOf(solicitud(1L, "PENDIENTE"))

            val vm = AdminViewModel(repository)
            vm.cargarSolicitudes()
            advanceUntilIdle()

            assertEquals(1, vm.solicitudes.value.size)
            assertFalse(vm.cargando.value)
        }

    @Test
    fun errorAlCargarSolicitudesMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.listarSolicitudesProductoAdmin()
            } throws RuntimeException()

            val vm = AdminViewModel(repository)
            vm.cargarSolicitudes()
            advanceUntilIdle()

            assertTrue(vm.mensaje.value.isNotBlank())
            assertFalse(vm.cargando.value)
        }

    @Test
    fun actualizarEstadoSolicitudModificaLaLista() =
        runTest(mainDispatcherRule.dispatcher) {
            val original = solicitud(1L, "PENDIENTE")
            val actualizado = solicitud(1L, "CONTACTADA")

            coEvery {
                repository.listarSolicitudesProductoAdmin()
            } returns listOf(original)

            coEvery {
                repository.actualizarEstadoSolicitud(1L, "CONTACTADA")
            } returns actualizado

            val vm = AdminViewModel(repository)
            vm.cargarSolicitudes()
            advanceUntilIdle()

            vm.actualizarEstadoSolicitud(original, "CONTACTADA")
            advanceUntilIdle()

            assertEquals("CONTACTADA", vm.solicitudes.value[0].estado)
        }

    @Test
    fun errorAlActualizarSolicitudMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            val original = solicitud(1L, "PENDIENTE")

            coEvery {
                repository.listarSolicitudesProductoAdmin()
            } returns listOf(original)

            coEvery {
                repository.actualizarEstadoSolicitud(1L, "CONTACTADA")
            } throws RuntimeException()

            val vm = AdminViewModel(repository)
            vm.cargarSolicitudes()
            advanceUntilIdle()

            vm.actualizarEstadoSolicitud(original, "CONTACTADA")
            advanceUntilIdle()

            assertEquals(
                "No se pudo actualizar el estado de la consulta.",
                vm.mensaje.value
            )
        }
}
