package com.example.mastermartiniaprende.ui.components

import com.example.mastermartiniaprende.R
import com.example.mastermartiniaprende.model.Curso

/** Devuelve una portada local del curso, incluso para cursos antiguos sin clave de imagen. */
fun recursoImagenCurso(curso: Curso): Int? {
    val clave = curso.imagenKey?.trim()?.lowercase()
    val titulo = curso.titulo.lowercase()

    return when {
        clave == "galletas" || titulo.contains("galleta") -> R.drawable.foto_galletas_pexels
        clave == "tartaletas" || titulo.contains("tartaleta") -> R.drawable.foto_tartaletas_pexels
        clave == "chocolate" || curso.id == 1 -> R.drawable.foto_chocolate_pexels
        clave == "pasteleria" || curso.id == 2 -> R.drawable.foto_pasteleria_pexels
        clave == "masas" || curso.id == 3 -> R.drawable.foto_croissants_pexels
        else -> null
    }
}
