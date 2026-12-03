
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.network.ApiClients
import com.example.mastermartiniaprende.network.RecetasPublicasApi
import com.example.mastermartiniaprende.network.RecetaPublicaDto
import com.example.mastermartiniaprende.network.RecetaPublicaResponse
import com.example.mastermartiniaprende.viewmodel.InspiracionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class InspiracionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val api = mockk<ApiClients>()
    private val recetasApi = mockk<RecetasPublicasApi>()

    private fun crearViewModel(): InspiracionViewModel {
        every { api.recetasPublicas } returns recetasApi
        return InspiracionViewModel(api)
    }

    private fun receta() = RecetaPublicaDto(
        id = "52772",
        nombre = "Chocolate Cake",
        categoria = "Dessert",
        origen = "British",
        instrucciones = "Preparar y hornear la mezcla.",
        imagenUrl = "https://example.com/cake.jpg"
    )

    @Test
    fun iniciaConBusquedaDeChocolate() {
        val vm = crearViewModel()

        assertEquals("chocolate", vm.busqueda.value)
        assertTrue(vm.recetas.value.isEmpty())
        assertFalse(vm.cargando.value)
        assertEquals("", vm.mensaje.value)
    }

    @Test
    fun busquedaVaciaMuestraMensaje() {
        val vm = crearViewModel()

        vm.busqueda.value = "   "
        vm.buscar()

        assertEquals(
            "Escribe un ingrediente o receta para buscar.",
            vm.mensaje.value
        )

        coVerify(exactly = 0) {
            recetasApi.buscar(any())
        }
    }

    @Test
    fun busquedaExitosaMuestraRecetas() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                recetasApi.buscar("chocolate")
            } returns RecetaPublicaResponse(listOf(receta()))

            val vm = crearViewModel()

            vm.buscar()
            advanceUntilIdle()

            assertEquals(1, vm.recetas.value.size)
            assertEquals("Chocolate Cake", vm.recetas.value[0].nombre)
            assertEquals("", vm.mensaje.value)
            assertFalse(vm.cargando.value)
        }

    @Test
    fun busquedaSinResultadosMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                recetasApi.buscar("xyz")
            } returns RecetaPublicaResponse(emptyList())

            val vm = crearViewModel()
            vm.busqueda.value = "xyz"

            vm.buscar()
            advanceUntilIdle()

            assertTrue(vm.recetas.value.isEmpty())
            assertEquals(
                "No encontramos recetas con ese término.",
                vm.mensaje.value
            )
        }

    @Test
    fun respuestaNulaSeInterpretaComoListaVacia() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                recetasApi.buscar(any())
            } returns RecetaPublicaResponse(null)

            val vm = crearViewModel()

            vm.buscar()
            advanceUntilIdle()

            assertTrue(vm.recetas.value.isEmpty())
            assertTrue(vm.mensaje.value.contains("No encontramos"))
        }

    @Test
    fun errorDeConexionMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                recetasApi.buscar(any())
            } throws RuntimeException("Sin internet")

            val vm = crearViewModel()

            vm.buscar()
            advanceUntilIdle()

            assertTrue(vm.mensaje.value.contains("No pudimos cargar las recetas"))
            assertFalse(vm.cargando.value)
        }

    @Test
    fun busquedaEliminaEspaciosExternos() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                recetasApi.buscar("torta")
            } returns RecetaPublicaResponse(listOf(receta()))

            val vm = crearViewModel()
            vm.busqueda.value = "  torta  "

            vm.buscar()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                recetasApi.buscar("torta")
            }

            assertEquals(1, vm.recetas.value.size)
        }
}
