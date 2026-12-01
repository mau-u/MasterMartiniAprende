package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.network.UsuarioDto
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.viewmodel.AdminViewModel

private val rolesDisponibles = listOf("APRENDIZ", "EMPRENDEDOR", "INSTRUCTOR", "ADMINISTRADOR")

@Composable
fun AdminUsuariosScreen(
    viewModel: AdminViewModel,
    emailAdministrador: String
) {
    val usuarios = viewModel.usuarios.value
    val rolCount = rolesDisponibles.associateWith { rol -> usuarios.count { it.rol == rol } }
    var usuarioPorEliminar by remember { mutableStateOf<UsuarioDto?>(null) }
    LaunchedEffect(Unit) { viewModel.cargarUsuarios() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MarcaMasterMartini()
                Text("Personas y perfiles", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Administra quién aprende, emprende o enseña en la plataforma.",
                    style = MaterialTheme.typography.bodyLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rolesDisponibles.forEach { rol ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when (rol) {
                                "APRENDIZ" -> MaterialTheme.colorScheme.primaryContainer
                                "EMPRENDEDOR" -> MaterialTheme.colorScheme.secondaryContainer
                                "INSTRUCTOR" -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            }
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text("${rolCount[rol] ?: 0}", style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold)
                                Text(rol.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (viewModel.mensaje.value.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Text(viewModel.mensaje.value, modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cuentas registradas", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = viewModel::cargarUsuarios, enabled = !viewModel.cargando.value) {
                        Text("Actualizar")
                    }
                }
            }
        }

        if (viewModel.cargando.value && usuarios.isEmpty()) {
            item {
                Row(Modifier.fillMaxWidth().padding(22.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (usuarios.isEmpty()) {
            item {
                Text("Aún no hay cuentas para mostrar.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            items(usuarios, key = { it.id }) { usuario ->
                TarjetaUsuarioAdmin(
                    usuario = usuario,
                    puedeEliminar = !usuario.email.equals(emailAdministrador, ignoreCase = true),
                    puedeCambiarRol = !usuario.email.equals(emailAdministrador, ignoreCase = true),
                    onCambiarRol = { viewModel.cambiarRol(usuario, it) },
                    onEliminar = { usuarioPorEliminar = usuario }
                )
            }
        }
    }

    usuarioPorEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioPorEliminar = null },
            title = { Text("¿Eliminar esta cuenta?") },
            text = { Text("Se quitará el acceso de ${usuario.nombre}. Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.eliminarUsuario(usuario)
                    usuarioPorEliminar = null
                }) { Text("Eliminar cuenta") }
            },
            dismissButton = {
                TextButton(onClick = { usuarioPorEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TarjetaUsuarioAdmin(
    usuario: UsuarioDto,
    puedeEliminar: Boolean,
    puedeCambiarRol: Boolean,
    onCambiarRol: (String) -> Unit,
    onEliminar: () -> Unit
) {
    var menuAbierto by remember(usuario.rol) { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(usuario.email, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${usuario.tipoNegocio.ifBlank { "Tipo de negocio no informado" }} · ${usuario.rol.replace('_', ' ')}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { menuAbierto = true }, enabled = puedeCambiarRol) {
                    Text("Cambiar perfil")
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    rolesDisponibles.filterNot { it == usuario.rol }.forEach { nuevoRol ->
                        DropdownMenuItem(
                            text = { Text(nuevoRol.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }) },
                            onClick = {
                                menuAbierto = false
                                onCambiarRol(nuevoRol)
                            }
                        )
                    }
                }
                if (puedeEliminar) {
                    TextButton(onClick = onEliminar) { Text("Eliminar cuenta", color = MaterialTheme.colorScheme.error) }
                } else {
                    Text("Tu cuenta", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
