package com.example.mastermartiniaprende.viewmodel

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.network.PublicacionComunidadDto
import com.example.mastermartiniaprende.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ComunidadViewModel(private val repository: AppRepository) : ViewModel() {
    var publicaciones = mutableStateOf<List<PublicacionComunidadDto>>(emptyList())
        private set
    var cargando = mutableStateOf(false)
        private set
    var publicando = mutableStateOf(false)
        private set
    var comentando = mutableStateOf(false)
        private set
    var mensaje = mutableStateOf("")
        private set
    var mensajeComentario = mutableStateOf("")
        private set

    fun cargarPublicaciones() {
        viewModelScope.launch {
            cargando.value = true
            try {
                publicaciones.value = repository.listarPublicacionesComunidad()
                mensaje.value = ""
            } catch (_: Exception) {
                mensaje.value = "No se pudo cargar la comunidad. Revisa que el servicio de resultados esté iniciado."
            } finally {
                cargando.value = false
            }
        }
    }

    fun publicar(
        resolver: ContentResolver,
        uri: Uri,
        cursoId: Int,
        cursoTitulo: String,
        nombreAutor: String,
        mensajeAutor: String,
        alPublicar: () -> Unit = {}
    ) {
        if (publicando.value) return
        viewModelScope.launch {
            publicando.value = true
            mensaje.value = ""
            try {
                val publicacion = repository.publicarEnComunidad(
                    resolver, uri, cursoId, cursoTitulo, nombreAutor, mensajeAutor.ifBlank { null }
                )
                publicaciones.value = listOf(publicacion) + publicaciones.value
                mensaje.value = "Tu foto se compartió con la comunidad."
                alPublicar()
            } catch (error: IllegalArgumentException) {
                mensaje.value = error.message ?: "Revisa la foto seleccionada."
            } catch (_: Exception) {
                mensaje.value = "No se pudo publicar la foto. Revisa la conexión e inténtalo nuevamente."
            } finally {
                publicando.value = false
            }
        }
    }

    fun cambiarMeGusta(publicacion: PublicacionComunidadDto) {
        viewModelScope.launch {
            try {
                reemplazar(repository.reaccionarPublicacion(publicacion.id, publicacion.meGusta))
            } catch (_: Exception) {
                mensaje.value = "No se pudo actualizar el me gusta."
            }
        }
    }

    fun comentar(publicacion: PublicacionComunidadDto, nombreAutor: String, comentario: String) {
        val limpio = comentario.trim()
        if (limpio.isBlank() || comentando.value) return
        viewModelScope.launch {
            comentando.value = true
            mensajeComentario.value = ""
            try {
                reemplazar(repository.comentarPublicacion(publicacion.id, nombreAutor, limpio))
                mensajeComentario.value = "Comentario publicado."
            } catch (_: Exception) {
                mensajeComentario.value = "No se pudo publicar el comentario. Inténtalo nuevamente."
            } finally {
                comentando.value = false
            }
        }
    }

    fun eliminarComentario(id: Long) {
        viewModelScope.launch {
            try {
                reemplazar(repository.eliminarComentarioComunidad(id))
                mensajeComentario.value = "Comentario eliminado."
            } catch (_: Exception) {
                mensajeComentario.value = "No se pudo eliminar el comentario. Revisa tus permisos e inténtalo nuevamente."
            }
        }
    }

    fun limpiarMensajeComentario() {
        mensajeComentario.value = ""
    }

    suspend fun descargarImagen(ruta: String): ImageBitmap? = withContext(Dispatchers.IO) {
        try {
            val bytes = repository.descargarFotoComunidad(ruta)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun reemplazar(actualizada: PublicacionComunidadDto) {
        publicaciones.value = publicaciones.value.map { if (it.id == actualizada.id) actualizada else it }
    }
}
