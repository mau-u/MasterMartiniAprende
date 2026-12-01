package com.example.mastermartiniaprende.model

object CalculadoraProgreso {
    fun cantidadCompletadas(totalClases: Int, clasesCompletadas: Set<Int>): Int {
        if (totalClases <= 0) return 0
        return clasesCompletadas.count { it in 1..totalClases }
    }

    fun porcentaje(totalClases: Int, clasesCompletadas: Set<Int>): Int {
        if (totalClases <= 0) return 0
        return cantidadCompletadas(totalClases, clasesCompletadas) * 100 / totalClases
    }
}
