package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.mastermartiniaprende.model.ClaseCurso
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.network.ClaseCursoDto
import com.example.mastermartiniaprende.network.CursoRequest
import com.example.mastermartiniaprende.viewmodel.CatalogoViewModel

private data class ClaseCursoFormulario(
    val titulo: String = "",
    val descripcion: String = "",
    val duracion: String = "15",
    val materiales: String = "",
    val ingredientes: String = "",
    val rendimiento: String = "",
    val pasos: String = "",
    val consejos: String = ""
)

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
    var clasesContenido by remember(cursoEditando?.id) {
        mutableStateOf(cursoEditando?.clases?.map(::aFormulario)
            ?.takeIf { it.isNotEmpty() } ?: listOf(ClaseCursoFormulario()))
    }
    var error by remember { mutableStateOf("") }
    val esAdministrador = rolUsuario.equals("ADMINISTRADOR", ignoreCase = true)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onVolver) { Text("‹ Volver") }
        Text(
            if (esAdministrador) "Administración de cursos" else "Espacio del instructor",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (esAdministrador) "Crea cursos completos con sus clases y recetas paso a paso."
            else "Prepara cursos completos con recetas para compartir con tus estudiantes.",
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedTextField(titulo, { titulo = it }, label = { Text("Nombre del curso") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción del curso") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        OutlinedTextField(nivel, { nivel = it }, label = { Text("Nivel") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        Text("Clases y recetas (${clasesContenido.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Cada clase se guarda como parte del curso. Las personas podrán abrirla, seguir sus pasos y registrar su avance.",
            style = MaterialTheme.typography.bodyMedium)

        clasesContenido.forEachIndexed { index, clase ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row {
                        Text("Clase ${index + 1}", modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (clasesContenido.size > 1) {
                            TextButton(onClick = {
                                clasesContenido = clasesContenido.toMutableList().also { it.removeAt(index) }
                            }) { Text("Quitar") }
                        }
                    }
                    OutlinedTextField(clase.titulo,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(titulo = valor) } },
                        label = { Text("Nombre de la clase o receta") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(clase.descripcion,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(descripcion = valor) } },
                        label = { Text("Qué aprenderá la persona") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(clase.duracion,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(duracion = valor.filter(Char::isDigit).take(3)) } },
                        label = { Text("Duración en minutos") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(clase.ingredientes,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(ingredientes = valor) } },
                        label = { Text("Ingredientes, uno por línea") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(clase.materiales,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(materiales = valor) } },
                        label = { Text("Utensilios y materiales, uno por línea") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(clase.rendimiento,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(rendimiento = valor) } },
                        label = { Text("Rendimiento de la receta (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(clase.pasos,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(pasos = valor) } },
                        label = { Text("Preparación, un paso por línea") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                    OutlinedTextField(clase.consejos,
                        { valor -> clasesContenido = clasesContenido.actualizar(index) { copy(consejos = valor) } },
                        label = { Text("Consejos, uno por línea (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            }
        }

        OutlinedButton(
            onClick = { clasesContenido = clasesContenido + ClaseCursoFormulario() },
            modifier = Modifier.fillMaxWidth(), enabled = clasesContenido.size < 20
        ) { Text("Agregar otra clase o receta") }

        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        val mensajeViewModel = viewModel.mensaje.value
        if (mensajeViewModel.isNotBlank()) {
            val esError = mensajeViewModel.startsWith("No se pudo") ||
                mensajeViewModel.startsWith("Solo instructores") ||
                mensajeViewModel.startsWith("Tu sesión") ||
                mensajeViewModel.startsWith("El servidor")
            Text(mensajeViewModel, color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        }

        Button(
            enabled = !viewModel.creandoCurso.value,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val datosValidos = titulo.isNotBlank() && categoria.isNotBlank() && descripcion.isNotBlank() &&
                    nivel.isNotBlank() && clasesContenido.isNotEmpty() && clasesContenido.all { clase ->
                        clase.titulo.isNotBlank() && clase.descripcion.isNotBlank() &&
                            (clase.duracion.toIntOrNull()?.let { it in 1..300 } == true) &&
                            clase.pasos.lineasLimpias().isNotEmpty()
                    }
                if (!datosValidos) {
                    error = "Completa los datos del curso y agrega al menos un paso en cada clase."
                } else {
                    error = ""
                    val clases = clasesContenido.map { clase ->
                        ClaseCursoDto(
                            titulo = clase.titulo.trim(),
                            descripcion = clase.descripcion.trim(),
                            duracionMinutos = clase.duracion.toInt(),
                            materiales = clase.materiales.lineasLimpias(),
                            ingredientes = clase.ingredientes.lineasLimpias(),
                            rendimiento = clase.rendimiento.trim().ifBlank { null },
                            pasos = clase.pasos.lineasLimpias(),
                            consejos = clase.consejos.lineasLimpias()
                        )
                    }
                    val request = CursoRequest(
                        titulo = titulo.trim(), categoria = categoria.trim(), descripcion = descripcion.trim(),
                        nivel = nivel.trim(), cantidadClases = clases.size,
                        imagenKey = cursoEditando?.imagenKey?.takeUnless { it == "por_agregar" } ?: "pasteleria",
                        clases = clases
                    )
                    val editandoId = cursoEditando?.id
                    val onGuardado: (Boolean) -> Unit = { ok ->
                        if (ok) {
                            cursoEditando = null
                            if (editandoId == null) {
                                titulo = ""
                                categoria = ""
                                descripcion = ""
                                nivel = "Inicial"
                                clasesContenido = listOf(ClaseCursoFormulario())
                            }
                        }
                    }
                    if (cursoEditando == null) viewModel.crearCurso(request, onGuardado)
                    else viewModel.actualizarCurso(cursoEditando!!.id, request, onGuardado)
                }
            }
        ) {
            Text(when {
                viewModel.creandoCurso.value -> "Guardando curso..."
                cursoEditando == null -> "Crear curso completo"
                else -> "Guardar curso y recetas"
            })
        }
        if (cursoEditando != null) {
            OutlinedButton(onClick = { cursoEditando = null; error = "" }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar edición")
            }
        }

        Text(if (esAdministrador) "Todos los cursos" else "Cursos que tú creaste",
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        viewModel.cursosGestionables().forEach { curso ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(curso.titulo, style = MaterialTheme.typography.titleSmall)
                    Text("${curso.categoria} · ${curso.cantidadClases} clases y recetas")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { cursoEditando = curso; error = "" }) { Text("Editar") }
                        TextButton(onClick = { viewModel.eliminarCurso(curso.id) }) { Text("Retirar") }
                    }
                }
            }
        }
    }
}

private fun aFormulario(clase: ClaseCurso) = ClaseCursoFormulario(
    titulo = clase.titulo,
    descripcion = clase.descripcion,
    duracion = clase.duracionMinutos.toString(),
    materiales = clase.materiales.joinToString("\n"),
    ingredientes = clase.ingredientes.joinToString("\n"),
    rendimiento = clase.rendimiento.orEmpty(),
    pasos = clase.pasos.joinToString("\n"),
    consejos = clase.consejos.joinToString("\n")
)

private fun List<ClaseCursoFormulario>.actualizar(
    indice: Int,
    cambio: ClaseCursoFormulario.() -> ClaseCursoFormulario
): List<ClaseCursoFormulario> = toMutableList().also { it[indice] = it[indice].cambio() }

private fun String.lineasLimpias(): List<String> =
    lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
