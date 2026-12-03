package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.viewmodel.AuthViewModel

@Composable
fun PerfilScreen(
    viewModel: AuthViewModel,
    onCerrarSesion: () -> Unit,
    onVerLogros: () -> Unit = {},
    onAbrirCursos: () -> Unit = {},
    onGestionarCursos: () -> Unit = {},
    onGestionarUsuarios: () -> Unit = {},
    onVerSolicitudes: () -> Unit = {},
    onAbrirTienda: () -> Unit = {}
) {
    val usuario = viewModel.perfilActual.value
    val rol = usuario?.rol?.uppercase() ?: "EMPRENDEDOR"
    val esEmprendedor = rol == "EMPRENDEDOR"
    var editando by remember { mutableStateOf(false) }
    var nombre by remember(usuario?.nombre) { mutableStateOf(usuario?.nombre.orEmpty()) }
    var negocio by remember(usuario?.tipoNegocio) { mutableStateOf(usuario?.tipoNegocio.orEmpty()) }
    var tamanio by remember(usuario?.tamanioNegocio) { mutableStateOf(usuario?.tamanioNegocio.orEmpty()) }
    var intereses by remember(usuario?.intereses) { mutableStateOf(usuario?.intereses.orEmpty()) }

    val etiquetaRol = when (rol) {
        "APRENDIZ" -> "Aprendiz"
        "EMPRENDEDOR" -> "Emprendedor / vendedor"
        "INSTRUCTOR" -> "Instructor"
        "ADMINISTRADOR" -> "Administrador"
        else -> "Emprendedor / vendedor"
    }
    val tituloEspacio = when (rol) {
        "APRENDIZ" -> "Mi aprendizaje"
        "EMPRENDEDOR" -> "Mi emprendimiento"
        "INSTRUCTOR" -> "Mi espacio docente"
        "ADMINISTRADOR" -> "Administración"
        else -> "Mi perfil"
    }
    val descripcionRol = when (rol) {
        "APRENDIZ" -> "Aquí puedes volver a tus cursos, seguir tu avance y guardar tus resultados."
        "EMPRENDEDOR" -> "Mantén los datos de tu negocio a mano y encuentra recursos para hacerlo crecer."
        "INSTRUCTOR" -> "Desde aquí puedes preparar y mantener los cursos que compartes con tus estudiantes."
        "ADMINISTRADOR" -> "Accede a la organización de cursos y a la vitrina de productos."
        else -> "Tu cuenta reúne tus datos y accesos de Master Martini Aprende."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MarcaMasterMartini()

        Text("Mi perfil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val inicial = usuario?.nombre?.firstOrNull()?.uppercaseChar()?.toString() ?: "M"
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        inicial,
                        modifier = Modifier.padding(horizontal = 25.dp, vertical = 13.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(usuario?.nombre ?: "Usuario", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text(usuario?.email ?: "No hay una sesión activa", style = MaterialTheme.typography.bodyLarge)
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        etiquetaRol,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tituloEspacio, style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                Text(descripcionRol, style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)

                when (rol) {
                    "APRENDIZ" -> {
                        Button(onClick = onAbrirCursos, modifier = Modifier.fillMaxWidth()) {
                            Text("Explorar mis cursos")
                        }
                        OutlinedButton(onClick = onVerLogros, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver mis logros y fotos")
                        }
                    }
                    "INSTRUCTOR" -> {
                        Button(onClick = onGestionarCursos, modifier = Modifier.fillMaxWidth()) {
                            Text("Gestionar mis cursos y recetas")
                        }
                        OutlinedButton(onClick = onVerSolicitudes, modifier = Modifier.fillMaxWidth()) {
                            Text("Revisar consultas y responder")
                        }
                    }
                    "ADMINISTRADOR" -> {
                        Button(onClick = onGestionarUsuarios, modifier = Modifier.fillMaxWidth()) {
                            Text("Revisar personas y perfiles")
                        }
                        Button(onClick = onGestionarCursos, modifier = Modifier.fillMaxWidth()) {
                            Text("Administrar cursos")
                        }
                        OutlinedButton(onClick = onVerSolicitudes, modifier = Modifier.fillMaxWidth()) {
                            Text("Revisar consultas de productos")
                        }
                        OutlinedButton(onClick = onAbrirTienda, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver productos Master Martini")
                        }
                    }
                    else -> {
                        Button(onClick = onAbrirTienda, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver ingredientes Master Martini")
                        }
                        OutlinedButton(onClick = onAbrirCursos, modifier = Modifier.fillMaxWidth()) {
                            Text("Continuar aprendiendo")
                        }
                        OutlinedButton(onClick = onVerLogros, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver mis trofeos y fotos")
                        }
                    }
                }
            }
        }

        if (esEmprendedor) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Datos de mi negocio", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    if (editando) {
                        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(negocio, { negocio = it }, label = { Text("Tipo de negocio") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(tamanio, { tamanio = it }, label = { Text("Tamaño del negocio") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(intereses, { intereses = it }, label = { Text("Temas que te interesan") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.actualizarPerfil(nombre, negocio, tamanio.ifBlank { null }, intereses.ifBlank { null }) {
                                    if (it) editando = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !viewModel.cargando.value
                        ) { Text("Guardar mis datos") }
                        OutlinedButton(onClick = { editando = false }, modifier = Modifier.fillMaxWidth()) {
                            Text("Cancelar")
                        }
                    } else {
                        Text(negocio.ifBlank { "Tipo de negocio no informado" }, style = MaterialTheme.typography.bodyLarge)
                        if (tamanio.isNotBlank()) Text("Tamaño: $tamanio", style = MaterialTheme.typography.bodyMedium)
                        if (intereses.isNotBlank()) Text("Me interesa: $intereses", style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(onClick = { editando = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Editar mi negocio")
                        }
                    }
                }
            }
        }

        Text(
            "Tu cuenta se sincroniza con el servidor. Las fotografías de tus resultados se conservan en este dispositivo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) { Text("Cerrar sesión", style = MaterialTheme.typography.titleMedium) }
    }
}
