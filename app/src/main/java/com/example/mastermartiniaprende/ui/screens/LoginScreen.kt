package com.example.mastermartiniaprende.ui.screens

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mastermartiniaprende.ui.components.IconoErrorCampo
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.ui.components.MensajeErrorAnimado
import com.example.mastermartiniaprende.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    onLoginExitoso: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    val iniciarSesion = {
        viewModel.login(email, password) { usuario ->
            if (usuario != null) {
                onLoginExitoso(usuario.email)
            }
        }
    }

    val solicitarAccesoRedLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            iniciarSesion()
        } else {
            viewModel.mensaje.value =
                "Permite el acceso a la red local para conectar con los cursos."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        MarcaMasterMartini(grande = true)

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Iniciar sesión",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.errorEmailLogin.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = viewModel.errorEmailLogin.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorEmailLogin.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorEmailLogin.value
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                viewModel.errorPasswordLogin.value = null
                viewModel.mensaje.value = ""
            },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = viewModel.errorPasswordLogin.value != null,
            trailingIcon = {
                IconoErrorCampo(
                    visible = viewModel.errorPasswordLogin.value != null
                )
            },
            supportingText = {
                MensajeErrorAnimado(
                    mensaje = viewModel.errorPasswordLogin.value
                )
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val necesitaPermisoRedLocal = Build.VERSION.SDK_INT >= 37 &&
                    context.checkSelfPermission("android.permission.ACCESS_LOCAL_NETWORK") !=
                    PackageManager.PERMISSION_GRANTED

                if (necesitaPermisoRedLocal) {
                    solicitarAccesoRedLocal.launch("android.permission.ACCESS_LOCAL_NETWORK")
                } else {
                    iniciarSesion()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.cargando.value
        ) {
            Text(
                if (viewModel.cargando.value) {
                    "Ingresando…"
                } else {
                    "Entrar"
                }
            )
        }

        TextButton(
            onClick = { navController.navigate("recuperarPassword") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("¿Olvidaste tu contraseña?") }

        Text("Cuentas de prueba locales (clave: Demo1234!)", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AssistChip(onClick = { email = "aprendiz@demo.cl"; password = "Demo1234!" },
                label = { Text("Aprendiz") }, colors = AssistChipDefaults.assistChipColors())
            AssistChip(onClick = { email = "emprendedor@demo.cl"; password = "Demo1234!" },
                label = { Text("Emprendedor") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AssistChip(onClick = { email = "instructor@demo.cl"; password = "Demo1234!" },
                label = { Text("Instructor") })
            AssistChip(onClick = { email = "admin@demo.cl"; password = "Demo1234!" },
                label = { Text("Administrador") })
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
                modifier = Modifier.padding(top = 12.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        TextButton(
            onClick = {
                navController.navigate("register") {
                    popUpTo("login") {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al registro")
        }
    }
}
