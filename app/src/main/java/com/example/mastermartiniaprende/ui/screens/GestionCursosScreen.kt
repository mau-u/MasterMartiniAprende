package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.network.CursoRequest
import com.example.mastermartiniaprende.viewmodel.CatalogoViewModel

@Composable
fun GestionCursosScreen(
    viewModel: CatalogoViewModel,
    rolUsuario: String = "INSTRUCTOR",
    onVolver: () -> Unit
) {
    var cursoEditando by remember { mutableStateOf<Curso?>(null) }
    var titulo by remember(cursoEditando?.id) { mutableStateOf(cursoEditando?.titulo.orEmpty()) }
    var categoria by remember(cursoEditando?.id) { mutableStateOf(cursoEditando?.categoria.orEmpty()) }
    var descripcion by remember(cursoEditando?.id) { mutableStateOf(cursoEditando?.descripcion.orEmpty()) }
    var nivel by remember(cursoEditando?.id) { mutableStateOf(cursoEditando?.nivel ?: "Inicial") }
    var cantidad by remember(cursoEditando?.id) { mutableStateOf(cursoEditando?.cantidadClases?.toString().orEmpty()) }
    var error by remember { mutableStateOf("") }
    val esAdministrador = rolUsuario.equals("ADMINISTRADOR", ignoreCase = true)

    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onVolver) { Text("‹ Volver") }
        Text(
            if (esAdministrador) "Administración de cursos" else "Espacio del instructor",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (esAdministrador) {
                "Organiza la oferta de cursos que verán los aprendices."
            } else {
                "Prepara y actualiza los cursos que compartirás con tus estudiantes."
            },
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedTextField(titulo, { titulo = it }, label = { Text("Nombre del curso") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(nivel, { nivel = it }, label = { Text("Nivel") }, modifier = Modifier.weight(1f), singleLine = true)
            OutlinedTextField(cantidad, { cantidad = it.filter(Char::isDigit) }, label = { Text("Clases") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        val mensajeViewModel = viewModel.mensaje.value
        if (mensajeViewModel.isNotBlank()) {
            val esError = mensajeViewModel.startsWith("No se pudo") ||
                    mensajeViewModel.startsWith("Solo instructores") ||
                    mensajeViewModel.startsWith("Tu sesión") ||
                    mensajeViewModel.startsWith("El servidor")
            Text(
                text = mensajeViewModel,
                color = if (esError) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        }
        Button(
            enabled = !viewModel.creandoCurso.value,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val total = cantidad.toIntOrNull()
                if (titulo.isBlank() || categoria.isBlank() || descripcion.isBlank() || nivel.isBlank() || total == null || total < 1) {
                    error = "Completa todos los campos y usa al menos una clase."
                } else {
                    error = ""
                    val request = CursoRequest(titulo.trim(), categoria.trim(), descripcion.trim(), nivel.trim(), total,
                        cursoEditando?.imagenKey ?: "pasteleria")
                    val onGuardado: (Boolean) -> Unit = { ok -> if (ok) cursoEditando = null }
                    if (cursoEditando == null) viewModel.crearCurso(request, onGuardado)
                    else viewModel.actualizarCurso(cursoEditando!!.id, request, onGuardado)
                }
            }
        ) {
            Text(
                when {
                    viewModel.creandoCurso.value -> "Creando curso..."
                    cursoEditando == null -> "Crear curso"
                    else -> "Guardar cambios"
                }
            )
        }
        if (cursoEditando != null) {
            OutlinedButton(onClick = { cursoEditando = null; error = "" }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar edición")
            }
        }
        Text(
            if (esAdministrador) "Todos los cursos" else "Cursos que tú creaste",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.cursosGestionables(), key = { it.id }) { curso ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(curso.titulo, style = MaterialTheme.typography.titleSmall)
                        Text("${curso.categoria} · ${curso.cantidadClases} clases")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { cursoEditando = curso; error = "" }) { Text("Editar") }
                            TextButton(onClick = { viewModel.eliminarCurso(curso.id) }) { Text("Retirar") }
                        }
                    }
                }
            }
        }
    }
}
