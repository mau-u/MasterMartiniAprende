package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.network.UsuarioDto
import com.example.mastermartiniaprende.network.SolicitudProductoDto
import com.example.mastermartiniaprende.repository.AppRepository
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AppRepository) : ViewModel() {
    var usuarios = mutableStateOf<List<UsuarioDto>>(emptyList())
        private set
    var cargando = mutableStateOf(false)
        private set
    var mensaje = mutableStateOf("")
        private set
    var solicitudes = mutableStateOf<List<SolicitudProductoDto>>(emptyList())
        private set

    fun cargarUsuarios() {
        viewModelScope.launch {
            cargando.value = true
            try {
                usuarios.value = repository.listarUsuariosAdmin()
                mensaje.value = ""
            } catch (_: Exception) {
                mensaje.value = "No se pudo cargar la lista. Verifica que el servicio esté iniciado y que tu cuenta sea administradora."
            } finally {
                cargando.value = false
            }
        }
    }

    fun cambiarRol(usuario: UsuarioDto, nuevoRol: String) {
        viewModelScope.launch {
            try {
                val actualizado = repository.cambiarRolUsuario(usuario.id, nuevoRol)
                usuarios.value = usuarios.value.map { if (it.id == usuario.id) actualizado else it }
                mensaje.value = "Se actualizó el perfil de ${usuario.nombre}."
            } catch (_: Exception) {
                mensaje.value = "No se pudo cambiar el perfil. El servidor rechazó la solicitud."
            }
        }
    }

    fun eliminarUsuario(usuario: UsuarioDto) {
        viewModelScope.launch {
            try {
                repository.eliminarUsuarioAdmin(usuario.id)
                usuarios.value = usuarios.value.filterNot { it.id == usuario.id }
                mensaje.value = "Se eliminó la cuenta de ${usuario.nombre}."
            } catch (_: Exception) {
                mensaje.value = "No se pudo eliminar la cuenta."
            }
        }
    }

    fun cargarSolicitudes() {
        viewModelScope.launch {
            cargando.value = true
            try {
                solicitudes.value = repository.listarSolicitudesProductoAdmin()
                mensaje.value = ""
            } catch (_: Exception) {
                mensaje.value = "No se pudieron cargar las consultas. Revisa la conexión y que tu perfil tenga permiso para revisarlas."
            } finally {
                cargando.value = false
            }
        }
    }

    fun actualizarEstadoSolicitud(solicitud: SolicitudProductoDto, estado: String) {
        viewModelScope.launch {
            try {
                val actualizada = repository.actualizarEstadoSolicitud(solicitud.id, estado)
                solicitudes.value = solicitudes.value.map { if (it.id == solicitud.id) actualizada else it }
                mensaje.value = "Se actualizó la consulta de ${solicitud.nombre}."
            } catch (_: Exception) {
                mensaje.value = "No se pudo actualizar el estado de la consulta."
            }
        }
    }
}
