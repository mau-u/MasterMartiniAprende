package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.network.SolicitudProductoRequest
import com.example.mastermartiniaprende.repository.AppRepository
import kotlinx.coroutines.launch

class TiendaViewModel(private val repository: AppRepository) : ViewModel() {
    val cantidades = mutableStateMapOf<Int, Int>()
    var enviandoSolicitud = mutableStateOf(false)
        private set
    var solicitudEnviada = mutableStateOf(false)
        private set
    var mensajeSolicitud = mutableStateOf("")
        private set

    val unidadesEnLista: Int
        get() = cantidades.values.sum()

    fun agregar(productoId: Int) {
        cantidades[productoId] = (cantidades[productoId] ?: 0) + 1
    }

    fun quitar(productoId: Int) {
        val actual = cantidades[productoId] ?: return
        if (actual <= 1) cantidades.remove(productoId) else cantidades[productoId] = actual - 1
    }

    fun vaciarLista() {
        cantidades.clear()
    }

    fun enviarSolicitud(request: SolicitudProductoRequest) {
        if (enviandoSolicitud.value) return
        viewModelScope.launch {
            enviandoSolicitud.value = true
            mensajeSolicitud.value = ""
            try {
                repository.enviarSolicitudProducto(request)
                solicitudEnviada.value = true
                mensajeSolicitud.value = "Tu solicitud quedó registrada. Te contactaremos a la brevedad."
                vaciarLista()
            } catch (_: Exception) {
                solicitudEnviada.value = false
                mensajeSolicitud.value = "No pudimos enviar la solicitud. Revisa tu conexión e inténtalo nuevamente."
            } finally {
                enviandoSolicitud.value = false
            }
        }
    }
}
