
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.repository.LeccionRepository
import org.junit.Assert.*
import org.junit.Test

class LeccionRepositoryTest {

    @Test
    fun cursoUnoDevuelveCincoLecciones() {
        val lecciones = LeccionRepository.obtenerLeccionesPorCurso(1)

        assertEquals(5, lecciones.size)
    }

    @Test
    fun leccionesSeEntreganOrdenadasPorNumero() {
        val lecciones = LeccionRepository.obtenerLeccionesPorCurso(1)

        assertEquals(
            listOf(1, 2, 3, 4, 5),
            lecciones.map { it.numero }
        )
    }

    @Test
    fun cursoInexistenteDevuelveListaVacia() {
        val lecciones = LeccionRepository.obtenerLeccionesPorCurso(999)

        assertTrue(lecciones.isEmpty())
    }

    @Test
    fun buscarLeccionExistenteDevuelveSusDatos() {
        val leccion = LeccionRepository.obtenerLeccionPorId(103)

        assertNotNull(leccion)
        assertEquals("Preparación de la cobertura", leccion!!.titulo)
        assertEquals(1, leccion.cursoId)
    }

    @Test
    fun buscarLeccionInexistenteDevuelveNull() {
        val leccion = LeccionRepository.obtenerLeccionPorId(999)

        assertNull(leccion)
    }
}
