
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.viewmodel.LeccionViewModel
import org.junit.Assert.*
import org.junit.Test

class LeccionViewModelTest {

    @Test
    fun iniciaSinLeccionesSeleccionadas() {
        val viewModel = LeccionViewModel()

        assertTrue(viewModel.lecciones.value.isEmpty())
        assertNull(viewModel.leccionSeleccionada.value)
    }

    @Test
    fun cargarLeccionesObtieneLasDelCurso() {
        val viewModel = LeccionViewModel()

        viewModel.cargarLecciones(1)

        assertEquals(5, viewModel.lecciones.value.size)
        assertTrue(viewModel.lecciones.value.all { it.cursoId == 1 })
    }

    @Test
    fun obtenerLeccionPorIdDevuelveLaCorrecta() {
        val viewModel = LeccionViewModel()

        val leccion = viewModel.obtenerLeccionPorId(103)

        assertNotNull(leccion)
        assertEquals("Preparación de la cobertura", leccion!!.titulo)
    }

    @Test
    fun obtenerLeccionInexistenteDevuelveNull() {
        val viewModel = LeccionViewModel()

        assertNull(viewModel.obtenerLeccionPorId(999))
    }

    @Test
    fun seleccionarLeccionActualizaElEstado() {
        val viewModel = LeccionViewModel()

        viewModel.seleccionarLeccion(103)

        assertNotNull(viewModel.leccionSeleccionada.value)
        assertEquals(
            "Preparación de la cobertura",
            viewModel.leccionSeleccionada.value!!.titulo
        )
    }

    @Test
    fun seleccionarLeccionInexistenteLimpiaLaSeleccion() {
        val viewModel = LeccionViewModel()

        viewModel.seleccionarLeccion(103)
        viewModel.seleccionarLeccion(999)

        assertNull(viewModel.leccionSeleccionada.value)
    }
}
