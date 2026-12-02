
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.model.CalculadoraProgreso
import org.junit.Assert.*
import org.junit.Test

class CalculadoraProgresoTest {

    @Test
    fun calculaClasesCompletadasYPorcentaje() {
        val clases = setOf(1, 2, 4, 0, 8)

        assertEquals(3, CalculadoraProgreso.cantidadCompletadas(5, clases))
        assertEquals(60, CalculadoraProgreso.porcentaje(5, clases))
    }

    @Test
    fun cursoSinClasesTieneProgresoCero() {
        assertEquals(0, CalculadoraProgreso.cantidadCompletadas(0, setOf(1)))
        assertEquals(0, CalculadoraProgreso.porcentaje(-1, setOf(1)))
    }

    @Test
    fun cursoSinAvanceTieneCeroPorciento() {
        assertEquals(0, CalculadoraProgreso.porcentaje(4, emptySet()))
    }

    @Test
    fun cursoCompletadoTieneCienPorCiento() {
        val clases = setOf(1, 2, 3, 4, 5)

        assertEquals(100, CalculadoraProgreso.porcentaje(5, clases))
    }

    @Test
    fun ignoraClasesFueraDelRango() {
        val clases = setOf(-1, 0, 1, 2, 10)

        assertEquals(2, CalculadoraProgreso.cantidadCompletadas(5, clases))
    }

    @Test
    fun porcentajeSeCalculaCorrectamenteConDecimales() {
        assertEquals(33, CalculadoraProgreso.porcentaje(3, setOf(1)))
    }

    @Test
    fun totalNegativoDevuelveCeroClasesCompletadas() {
        assertEquals(0, CalculadoraProgreso.cantidadCompletadas(-5, setOf(1, 2)))
    }
}
