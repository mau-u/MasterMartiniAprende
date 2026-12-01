package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.network.ApiClients
import com.example.mastermartiniaprende.network.RecetaPublicaDto
import kotlinx.coroutines.launch

class InspiracionViewModel(private val api: ApiClients) : ViewModel() {
    var busqueda = mutableStateOf("chocolate")
    var recetas = mutableStateOf<List<RecetaPublicaDto>>(emptyList())
        private set
    var cargando = mutableStateOf(false)
        private set
    var mensaje = mutableStateOf("")
        private set

    fun buscar() {
        val termino = busqueda.value.trim()
        if (termino.isBlank()) {
            mensaje.value = "Escribe un ingrediente o receta para buscar."
            return
        }
        viewModelScope.launch {
            cargando.value = true
            try {
                recetas.value = api.recetasPublicas.buscar(termino).meals.orEmpty()
                mensaje.value = if (recetas.value.isEmpty()) "No encontramos recetas con ese término." else ""
            } catch (_: Exception) {
                mensaje.value = "No se pudo consultar la API externa. Revisa tu conexión a internet."
            } finally { cargando.value = false }
        }
    }
}
