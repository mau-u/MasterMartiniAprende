package com.example.mastermartiniaprende.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import com.example.mastermartiniaprende.R

private data class DestinoPrincipal(
    val ruta: String,
    val etiqueta: String,
    val icono: Int
)

@Composable
fun BarraNavegacionPrincipal(
    navController: NavController,
    rutaActual: String?,
    rolUsuario: String
) {
    val destinos = listOf(
        DestinoPrincipal("home", "Inicio", R.drawable.ic_nav_inicio),
        DestinoPrincipal("catalogo", "Cursos", R.drawable.ic_nav_explorar),
        DestinoPrincipal("comunidad", "Comunidad", R.drawable.ic_nav_personas),
        DestinoPrincipal("perfil", "Perfil", R.drawable.ic_nav_perfil)
    )
    val rutasPrincipales = destinos.map { it.ruta }.toSet()
    var destinoSeleccionado by rememberSaveable(rolUsuario) {
        mutableStateOf(rutaActual?.takeIf { it in rutasPrincipales } ?: "home")
    }

    LaunchedEffect(rutaActual, rolUsuario) {
        rutaActual?.let { ruta ->
            val rutaDeBarra = when {
                ruta in rutasPrincipales -> ruta
                ruta.startsWith("detalleCurso") || ruta.startsWith("detalleLeccion") || ruta.startsWith("resultadoFinal") -> "catalogo"
                ruta == "misLogros" -> "perfil"
                ruta == "inspiracion" -> "catalogo"
                ruta == "tienda" || ruta == "gestionarCursos" || ruta == "usuariosAdmin" ||
                    ruta == "solicitudesAdmin" || ruta == "misCursos" -> "home"
                else -> "home"
            }
            destinoSeleccionado = rutaDeBarra
        }
    }

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        destinos.forEach { destino ->
            NavigationBarItem(
                selected = destino.ruta == destinoSeleccionado,
                onClick = {
                    destinoSeleccionado = destino.ruta
                    if (destino.ruta == "home") {
                        val regreso = navController.popBackStack("home", inclusive = false)
                        if (!regreso) {
                            navController.navigate("home") { launchSingleTop = true }
                        }
                    } else if (rutaActual != destino.ruta) {
                        navController.navigate(destino.ruta) {
                            popUpTo("home") { saveState = false }
                            launchSingleTop = true
                            restoreState = false
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(destino.icono),
                        contentDescription = destino.etiqueta
                    )
                },
                label = { Text(destino.etiqueta) }
            )
        }
    }
}
