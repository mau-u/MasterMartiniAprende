
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.repository.AppRepository
import org.junit.Rule
import com.example.mastermartiniaprende.viewmodel.TiendaViewModel
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent

class TiendaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppRepository>(relaxed = true)

    @Test
    fun iniciaConListaVacia() {
        val vm = TiendaViewModel(repository)

        assertTrue(vm.cantidades.isEmpty())
        assertEquals(0, vm.unidadesEnLista)
    }

    @Test
    fun agregarProductoRegistraUnaUnidad() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)

        assertEquals(1, vm.cantidades[1])
        assertEquals(1, vm.unidadesEnLista)
    }

    @Test
    fun agregarMismoProductoAumentaCantidad() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.agregar(1)
        vm.agregar(1)

        assertEquals(3, vm.cantidades[1])
        assertEquals(3, vm.unidadesEnLista)
    }

    @Test
    fun agregarProductosDiferentesMantieneCantidades() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.agregar(2)
        vm.agregar(2)

        assertEquals(1, vm.cantidades[1])
        assertEquals(2, vm.cantidades[2])
        assertEquals(3, vm.unidadesEnLista)
    }

    @Test
    fun quitarProductoReduceCantidad() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.agregar(1)
        vm.quitar(1)

        assertEquals(1, vm.cantidades[1])
        assertEquals(1, vm.unidadesEnLista)
    }

    @Test
    fun quitarUltimaUnidadEliminaProducto() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.quitar(1)

        assertNull(vm.cantidades[1])
        assertTrue(vm.cantidades.isEmpty())
        assertEquals(0, vm.unidadesEnLista)
    }

    @Test
    fun quitarProductoInexistenteNoModificaLista() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.quitar(999)

        assertEquals(1, vm.unidadesEnLista)
        assertEquals(1, vm.cantidades[1])
    }

    @Test
    fun vaciarListaEliminaTodosLosProductos() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.agregar(2)
        vm.agregar(3)

        vm.vaciarLista()

        assertTrue(vm.cantidades.isEmpty())
        assertEquals(0, vm.unidadesEnLista)
    }

    @Test
    fun agregarProductoDespuesDeVaciarListaFunciona() {
        val vm = TiendaViewModel(repository)

        vm.agregar(1)
        vm.vaciarLista()
        vm.agregar(2)

        assertEquals(1, vm.unidadesEnLista)
        assertEquals(1, vm.cantidades[2])
        assertNull(vm.cantidades[1])
    }

    private fun solicitudRequest() = com.example.mastermartiniaprende.network.SolicitudProductoRequest(
        nombre = "Ana",
        correo = "ana@demo.cl",
        telefono = null,
        tipoNegocio = "Pastelería",
        productosSeleccionados = "Producto 1 x 2",
        mensaje = null,
        subtotalReferencia = 12000
    )

    private fun solicitudDto() = com.example.mastermartiniaprende.network.SolicitudProductoDto(
        id = 1,
        nombre = "Ana",
        correo = "ana@demo.cl",
        telefono = null,
        tipoNegocio = "Pastelería",
        productosSeleccionados = "Producto 1 x 2",
        mensaje = null,
        subtotalReferencia = 12000,
        estado = "PENDIENTE",
        creadaEn = "2026-12-01"
    )

    @Test
    fun envioExitosoConfirmaSolicitudYLimpiaLaLista() =
        kotlinx.coroutines.test.runTest(mainDispatcherRule.dispatcher) {
            val vm = TiendaViewModel(repository)
            val request = solicitudRequest()
            vm.agregar(1)
            io.mockk.coEvery { repository.enviarSolicitudProducto(request) } returns solicitudDto()

            vm.enviarSolicitud(request)
            advanceUntilIdle()

            assertTrue(vm.solicitudEnviada.value)
            assertFalse(vm.enviandoSolicitud.value)
            assertEquals(
                "Tu solicitud quedó registrada. Te contactaremos a la brevedad.",
                vm.mensajeSolicitud.value
            )
            assertTrue(vm.cantidades.isEmpty())
            io.mockk.coVerify(exactly = 1) { repository.enviarSolicitudProducto(request) }
        }

    @Test
    fun errorDeEnvioMuestraMensajeYConservaLaLista() =
        kotlinx.coroutines.test.runTest(mainDispatcherRule.dispatcher) {
            val vm = TiendaViewModel(repository)
            val request = solicitudRequest()
            vm.agregar(1)
            io.mockk.coEvery { repository.enviarSolicitudProducto(request) } throws java.io.IOException("sin conexión")

            vm.enviarSolicitud(request)
            advanceUntilIdle()

            assertFalse(vm.solicitudEnviada.value)
            assertFalse(vm.enviandoSolicitud.value)
            assertTrue(vm.mensajeSolicitud.value.startsWith("No pudimos enviar la solicitud."))
            assertEquals(1, vm.cantidades[1])
        }

    @Test
    fun noEnviaDosSolicitudesEnParalelo() =
        kotlinx.coroutines.test.runTest(mainDispatcherRule.dispatcher) {
            val vm = TiendaViewModel(repository)
            val request = solicitudRequest()
            val pendiente = kotlinx.coroutines.CompletableDeferred<com.example.mastermartiniaprende.network.SolicitudProductoDto>()
            io.mockk.coEvery { repository.enviarSolicitudProducto(request) } coAnswers { pendiente.await() }

            vm.enviarSolicitud(request)
            runCurrent()
            assertTrue(vm.enviandoSolicitud.value)
            vm.enviarSolicitud(request)
            io.mockk.coVerify(exactly = 1) { repository.enviarSolicitudProducto(request) }

            pendiente.complete(solicitudDto())
            advanceUntilIdle()
            assertTrue(vm.solicitudEnviada.value)
            assertFalse(vm.enviandoSolicitud.value)
        }
}
