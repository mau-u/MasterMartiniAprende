package com.example.mastermartiniaprende.model

data class Curso(
    val id: Int,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val nivel: String,
    val cantidadClases: Int,
    val imagenKey: String? = null,
    val instructorEmail: String? = null,
    val clases: List<ClaseCurso> = emptyList()
)

data class ClaseCurso(
    val titulo: String,
    val descripcion: String,
    val duracionMinutos: Int,
    val materiales: List<String> = emptyList(),
    val ingredientes: List<String> = emptyList(),
    val rendimiento: String? = null,
    val pasos: List<String> = emptyList(),
    val consejos: List<String> = emptyList()
)
