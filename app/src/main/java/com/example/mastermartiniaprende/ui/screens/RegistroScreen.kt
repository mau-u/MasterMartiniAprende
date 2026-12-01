package com.example.mastermartiniaprende.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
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
import com.example.mastermartiniaprende.ui.components.IconoErrorCampo
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.ui.components.MensajeErrorAnimado
import com.example.mastermartiniaprende.viewmodel.AuthViewModel

@Composable
fun RegistroScreen(
    navController: NavController,
    viewModel: AuthViewModel
) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var tipoNegocio by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var tamanioNegocio by remember { mutableStateOf("") }
    var intereses by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("EMPRENDEDOR") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MarcaMasterMartini(grande = true)

        Text(
            text = "Crea tu cuenta",
            style = MaterialTheme.typography.titleLarge
        )

        Text("¿Cómo participarás en el aula?", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = rol == "APRENDIZ", onClick = { rol = "APRENDIZ" }, label = { Text("Aprendiz") })
            FilterChip(selected = rol == "EMPRENDEDOR", onClick = { rol = "EMPRENDEDOR" }, label = { Text("Emprendedor") })
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                viewModel.errorNombreRegistro.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = viewModel.errorNombreRegistro.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorNombreRegistro.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorNombreRegistro.value
                )
            }
        )

        OutlinedTextField(
            value = tamanioNegocio,
            onValueChange = { tamanioNegocio = it },
            label = { Text("Tamaño del negocio (opcional)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )

        OutlinedTextField(
            value = intereses,
            onValueChange = { intereses = it },
            label = { Text("Temas que te interesan (opcional)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.errorEmailRegistro.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = viewModel.errorEmailRegistro.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorEmailRegistro.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorEmailRegistro.value
                )
            }
        )

        OutlinedTextField(
            value = tipoNegocio,
            onValueChange = {
                tipoNegocio = it
                viewModel.errorTipoNegocioRegistro.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Tipo de negocio o emprendimiento") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = viewModel.errorTipoNegocioRegistro.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorTipoNegocioRegistro.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorTipoNegocioRegistro.value,
                    mensajeAyuda = "Ej.: pastelería, panadería o cafetería"
                )
            }
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.errorPasswordRegistro.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = viewModel.errorPasswordRegistro.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorPasswordRegistro.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorPasswordRegistro.value
                )
            }

        )


        Button(
            onClick = {
                viewModel.registrar(
                    nombre = nombre,
                    email = email,
                    password = password,
                    tipoNegocio = tipoNegocio,
                    tamanioNegocio = tamanioNegocio.ifBlank { null },
                    intereses = intereses.ifBlank { null },
                    rol = rol
                ) { registroExitoso ->
                    if (registroExitoso) {
                        navController.navigate("login") {
                            popUpTo("register") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.cargando.value
        ) {
            Text(
                if (viewModel.cargando.value) {
                    "Guardando cuenta…"
                } else {
                    "Crear cuenta"
                }
            )
        }

        AnimatedVisibility(
            visible = viewModel.mensaje.value.isNotBlank(),
            enter = fadeIn(tween(220)) +
                    slideInVertically(
                        initialOffsetY = { -it / 3 },
                        animationSpec = tween(220)
                    )
        ) {
            Text(
                text = viewModel.mensaje.value,
                modifier = Modifier.fillMaxWidth(),
                color = if (
                    viewModel.mensaje.value == "Registro exitoso"
                ) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }

        TextButton(
            onClick = {
                navController.navigate("login") {
                    launchSingleTop = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿Ya tienes cuenta? Inicia sesión")
        }
    }
}
