
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.repository.CursoRepository
import org.junit.Assert.*
import org.junit.Test

class CursoRepositoryTest {

    @Test
    fun obtenerCursosDevuelveCincoCursos() {
        assertEquals(5, CursoRepository.obtenerCursos().size)
    }

    @Test
    fun cursosTienenIdentificadoresUnicos() {
        val cursos = CursoRepository.obtenerCursos()
        val ids = cursos.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun todosLosCursosTienenInformacionValida() {
        CursoRepository.obtenerCursos().forEach {
            assertTrue(it.titulo.isNotBlank())
            assertTrue(it.categoria.isNotBlank())
            assertTrue(it.descripcion.isNotBlank())
            assertTrue(it.nivel.isNotBlank())
        }
    }

    @Test
    fun todosLosCursosTienenClasesAsignadas() {
        CursoRepository.obtenerCursos().forEach {
            assertTrue(it.cantidadClases > 0)
        }
    }

    @Test
    fun cursosTienenIdentificadoresEsperados() {
        assertEquals(
            listOf(1, 2, 3, 4, 5),
            CursoRepository.obtenerCursos().map { it.id }
        )
    }
}
