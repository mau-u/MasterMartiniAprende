package com.example.mastermartiniaprende.ui.screens

import android.Manifest
import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.network.PublicacionComunidadDto
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.viewmodel.ComunidadViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ComunidadScreen(
    viewModel: ComunidadViewModel,
    cursos: List<Curso>,
    usuario: Usuario?,
    fotosResultado: Map<Int, String> = emptyMap()
) {
    val context = LocalContext.current
    val posts = viewModel.publicaciones.value
    var fotoSeleccionada by remember { mutableStateOf<Uri?>(null) }
    var cursoSeleccionado by remember(cursos) { mutableStateOf(cursos.firstOrNull()) }
    var mensaje by remember { mutableStateOf("") }
    var mensajeFoto by remember { mutableStateOf("") }
    var idComentariosAbiertos by remember { mutableStateOf<Long?>(null) }
    var uriCamaraPendiente by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { fotoSeleccionada = it }
    val camara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { guardada ->
        fotoSeleccionada = if (guardada) uriCamaraPendiente else null
        mensajeFoto = if (guardada) "Foto lista para compartir." else "No se tomó una fotografía."
    }
    val abrirCamara: () -> Unit = {
        runCatching {
            val archivo = File(context.filesDir, "comunidad_${System.currentTimeMillis()}.jpg")
            archivo.createNewFile()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            uriCamaraPendiente = uri
            camara.launch(uri)
        }.onFailure {
            mensajeFoto = "No se pudo abrir la cámara."
        }
    }
    val pedirPermisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) abrirCamara()
        else mensajeFoto = "Permite el acceso a la cámara para tomar una foto."
    }

    LaunchedEffect(Unit) { viewModel.cargarPublicaciones() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MarcaMasterMartini()
                Text("Comunidad", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Comparte lo que preparaste, celebra los avances de otros y aprende en comunidad.",
                    style = MaterialTheme.typography.bodyLarge)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Comparte una preparación", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            if (cursos.isEmpty()) {
                                "Cuando completes un curso, podrás elegirlo aquí y compartir una foto de tu resultado."
                            } else {
                                "Elige uno de tus cursos completados y agrega una foto de tu resultado."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        SelectorCursoComunidad(cursos, cursoSeleccionado) { cursoSeleccionado = it }
                        OutlinedTextField(
                            value = mensaje,
                            onValueChange = { mensaje = it.take(800) },
                            label = { Text("Cuéntanos cómo te fue (opcional)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )
                        fotoSeleccionada?.let { FotoLocal(it, context.contentResolver) }
                        val rutaLogro = cursoSeleccionado?.let { fotosResultado[it.id] }
                        if (rutaLogro != null && File(rutaLogro).isFile) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        fotoSeleccionada = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            File(rutaLogro)
                                        )
                                        mensajeFoto = "Usando la foto guardada en tu logro."
                                    }.onFailure {
                                        mensajeFoto = "No se pudo abrir la foto de este logro."
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Usar la foto guardada de este logro") }
                        }
                        OutlinedButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                                    PackageManager.PERMISSION_GRANTED
                                ) abrirCamara() else pedirPermisoCamara.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Tomar foto con la cámara") }
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (fotoSeleccionada == null) "Elegir foto" else "Cambiar foto") }
                        if (mensajeFoto.isNotBlank()) {
                            Text(mensajeFoto, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        Button(
                            onClick = {
                                val curso = cursoSeleccionado
                                val foto = fotoSeleccionada
                                if (curso != null && foto != null) {
                                    viewModel.publicar(
                                        context.contentResolver,
                                        foto,
                                        curso.id,
                                        curso.titulo,
                                        usuario?.nombre?.takeIf(String::isNotBlank) ?: "Aprendiz",
                                        mensaje.trim(),
                                        alPublicar = {
                                            fotoSeleccionada = null
                                            uriCamaraPendiente = null
                                            mensajeFoto = ""
                                            mensaje = ""
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !viewModel.publicando.value && cursos.isNotEmpty() && cursoSeleccionado != null && fotoSeleccionada != null
                        ) {
                            if (viewModel.publicando.value) CircularProgressIndicator()
                            else Text("Publicar resultado")
                        }
                        if (viewModel.publicando.value) LinearProgressIndicator(Modifier.fillMaxWidth())
                        if (viewModel.mensaje.value.isNotBlank()) {
                            Text(viewModel.mensaje.value, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Lo que comparte la comunidad", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = viewModel::cargarPublicaciones, enabled = !viewModel.cargando.value) {
                        Text("Actualizar")
                    }
                }
            }
        }

        if (viewModel.cargando.value && posts.isEmpty()) {
            item {
                Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (posts.isEmpty()) {
            item {
                Text("Todavía no hay fotos compartidas. Puedes ser la primera persona en publicar.",
                    style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            items(posts, key = { it.id }) { post ->
                TarjetaPublicacionComunidad(
                    post = post,
                    viewModel = viewModel,
                    onMeGusta = { viewModel.cambiarMeGusta(post) },
                    onComentarios = {
                        viewModel.limpiarMensajeComentario()
                        idComentariosAbiertos = post.id
                    }
                )
            }
        }
    }

    val postComentarios = posts.firstOrNull { it.id == idComentariosAbiertos }
    if (postComentarios != null) {
        val rolUsuario = usuario?.rol?.uppercase()
        val puedeModerar = rolUsuario == "INSTRUCTOR" || rolUsuario == "ADMINISTRADOR"
        DialogoComentarios(
            post = postComentarios,
            comentando = viewModel.comentando.value,
            mensajeEstado = viewModel.mensajeComentario.value,
            puedeModerar = puedeModerar,
            onCerrar = { idComentariosAbiertos = null },
            onComentar = { viewModel.comentar(postComentarios, usuario?.nombre ?: "Aprendiz", it) },
            onEliminarComentario = viewModel::eliminarComentario
        )
    }
}

@Composable
private fun SelectorCursoComunidad(
    cursos: List<Curso>,
    seleccionado: Curso?,
    onSeleccionar: (Curso) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth(), enabled = cursos.isNotEmpty()) {
            Text(seleccionado?.titulo ?: "No hay cursos disponibles")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            cursos.forEach { curso ->
                DropdownMenuItem(
                    text = { Text(curso.titulo) },
                    onClick = { onSeleccionar(curso); abierto = false }
                )
            }
        }
    }
}

@Composable
private fun TarjetaPublicacionComunidad(
    post: PublicacionComunidadDto,
    viewModel: ComunidadViewModel,
    onMeGusta: () -> Unit,
    onComentarios: () -> Unit
) {
    var foto by remember(post.imagenUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(post.imagenUrl) { foto = viewModel.descargarImagen(post.imagenUrl) }
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(post.nombreAutor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(post.cursoTitulo, style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text("Compartido el ${post.creadaEn.take(10)}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (foto != null) {
                Image(
                    bitmap = foto!!,
                    contentDescription = "Resultado de ${post.cursoTitulo} compartido por ${post.nombreAutor}",
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("Cargando fotografía", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                post.mensaje?.takeIf(String::isNotBlank)?.let {
                    Text(it, style = MaterialTheme.typography.bodyLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onMeGusta) {
                        Text(if (post.meGusta) "Te gusta · ${post.cantidadMeGusta}" else "Me gusta · ${post.cantidadMeGusta}")
                    }
                    TextButton(onClick = onComentarios) {
                        Text("Comentarios · ${post.comentarios.size}")
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoComentarios(
    post: PublicacionComunidadDto,
    comentando: Boolean,
    mensajeEstado: String,
    puedeModerar: Boolean,
    onCerrar: () -> Unit,
    onComentar: (String) -> Unit,
    onEliminarComentario: (Long) -> Unit
) {
    var comentario by remember(post.id) { mutableStateOf("") }
    var comentarioPendienteEliminar by remember(post.id) { mutableStateOf<Long?>(null) }
    LaunchedEffect(post.comentarios.size) { comentario = "" }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Comentarios") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (post.comentarios.isEmpty()) {
                    Text("Sé la primera persona en comentar.", style = MaterialTheme.typography.bodyLarge)
                }
                post.comentarios.forEach { respuesta ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(respuesta.nombreAutor, style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold)
                            Text(respuesta.contenido, style = MaterialTheme.typography.bodyLarge)
                            if (puedeModerar) {
                                TextButton(onClick = { comentarioPendienteEliminar = respuesta.id }) {
                                    Text("Eliminar comentario")
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it.take(600) },
                    label = { Text("Escribe un comentario") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
                if (mensajeEstado.isNotBlank()) {
                    Text(mensajeEstado, style = MaterialTheme.typography.bodyMedium,
                        color = if (mensajeEstado.startsWith("No se pudo")) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onComentar(comentario) }, enabled = comentario.isNotBlank() && !comentando) {
                Text(if (comentando) "Publicando" else "Comentar")
            }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cerrar") } }
    )
    comentarioPendienteEliminar?.let { comentarioId ->
        AlertDialog(
            onDismissRequest = { comentarioPendienteEliminar = null },
            title = { Text("Eliminar comentario") },
            text = { Text("¿Quieres quitar este comentario de la publicación?") },
            confirmButton = {
                Button(onClick = {
                    onEliminarComentario(comentarioId)
                    comentarioPendienteEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { comentarioPendienteEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FotoLocal(uri: Uri, resolver: ContentResolver) {
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                resolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
            }.getOrNull()
        }
    }
    bitmap?.let {
        Image(bitmap = it.asImageBitmap(), contentDescription = "Vista previa de la foto seleccionada",
            modifier = Modifier.fillMaxWidth().height(210.dp), contentScale = ContentScale.Crop)
    }
}
