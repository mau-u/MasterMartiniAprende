package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.model.Leccion
import com.example.mastermartiniaprende.repository.LeccionRepository

class LeccionViewModel : ViewModel() {

    // Lista de lecciones del curso seleccionado
    var lecciones = mutableStateOf<List<Leccion>>(emptyList())
        private set

    // Lección que el usuario está consultando
    var leccionSeleccionada = mutableStateOf<Leccion?>(null)
        private set

    // Cargar las lecciones de un curso
    fun cargarLecciones(cursoId: Int) {
        lecciones.value =
            LeccionRepository.obtenerLeccionesPorCurso(cursoId)
    }

    fun cargarLecciones(curso: Curso) {
        val guardadas = curso.clases
        lecciones.value = if (guardadas.isNotEmpty()) {
            guardadas.mapIndexed { index, clase ->
                Leccion(
                    id = curso.id * 1000 + index + 1,
                    cursoId = curso.id,
                    numero = index + 1,
                    titulo = clase.titulo,
                    descripcion = clase.descripcion,
                    duracionMinutos = clase.duracionMinutos,
                    materiales = clase.materiales,
                    pasos = clase.pasos,
                    ingredientes = clase.ingredientes,
                    rendimiento = clase.rendimiento,
                    consejos = clase.consejos
                )
            }
        } else {
            LeccionRepository.obtenerLeccionesPorCurso(curso.id)
        }
    }

    // Buscar una lección por su identificador
    fun obtenerLeccionPorId(id: Int): Leccion? {
        return lecciones.value.find { it.id == id } ?: LeccionRepository.obtenerLeccionPorId(id)
    }

    // Seleccionar una lección para mostrar su contenido
    fun seleccionarLeccion(id: Int) {
        leccionSeleccionada.value = obtenerLeccionPorId(id)
    }
}
