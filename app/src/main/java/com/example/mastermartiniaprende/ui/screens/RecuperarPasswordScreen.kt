package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mastermartiniaprende.viewmodel.AuthViewModel

@Composable
fun RecuperarPasswordScreen(navController: NavController, viewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    var codigo by remember { mutableStateOf("") }
    var nuevaPassword by remember { mutableStateOf("") }
    var solicitado by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = { navController.popBackStack() }) { Text("‹ Volver") }
        Text("Recuperar contraseña", style = MaterialTheme.typography.headlineSmall)
        Text("Solicita un código temporal y define una nueva contraseña.")
        OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { viewModel.solicitarRecuperacion(email) { codigoDev ->
            solicitado = true
            if (!codigoDev.isNullOrBlank()) codigo = codigoDev
        } }, enabled = !viewModel.cargando.value, modifier = Modifier.fillMaxWidth()) {
            Text(if (viewModel.cargando.value) "Solicitando…" else "Solicitar código")
        }
        if (solicitado) {
            Text(viewModel.mensaje.value, style = MaterialTheme.typography.bodyMedium)
            viewModel.codigoRecuperacionDesarrollo.value?.let {
                Text("Código local de demostración: $it", color = MaterialTheme.colorScheme.primary)
            }
            OutlinedTextField(codigo, { codigo = it }, label = { Text("Código de seis dígitos") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(nuevaPassword, { nuevaPassword = it }, label = { Text("Nueva contraseña (8+ caracteres)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
            Button(onClick = { viewModel.restablecerPassword(email, codigo, nuevaPassword) { ok ->
                if (ok) navController.navigate("login") { popUpTo("recuperarPassword") { inclusive = true } }
            } }, enabled = !viewModel.cargando.value, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar nueva contraseña")
            }
        }
        if (viewModel.mensaje.value.isNotBlank() && !solicitado) {
            Text(viewModel.mensaje.value, color = MaterialTheme.colorScheme.error)
        }
    }
}
