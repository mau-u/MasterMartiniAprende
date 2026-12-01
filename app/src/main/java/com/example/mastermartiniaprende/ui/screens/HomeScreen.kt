package com.example.mastermartiniaprende.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mastermartiniaprende.R
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.ui.theme.CacaoOscuro
import com.example.mastermartiniaprende.viewmodel.AuthViewModel

private data class AtajoInicio(
    val titulo: String,
    val detalle: String,
    val icono: Int,
    val ruta: String
)

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    onCerrarSesion: () -> Unit
) {
    var mostrarContenido by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrarContenido = true }

    val usuario = viewModel.perfilActual.value
    val rol = usuario?.rol?.uppercase() ?: "EMPRENDEDOR"
    val nombre = usuario?.nombre?.substringBefore(" ")?.takeIf(String::isNotBlank) ?: ""
    val etiquetaRol = when (rol) {
        "APRENDIZ" -> "APRENDIZ"
        "EMPRENDEDOR" -> "EMPRENDEDOR / VENDEDOR"
        "INSTRUCTOR" -> "INSTRUCTOR"
        "ADMINISTRADOR" -> "ADMINISTRADOR"
        else -> "EMPRENDEDOR / VENDEDOR"
    }
    val saludoNombre = if (nombre.isNotBlank()) ", $nombre" else ""
    val titulo = when (rol) {
        "APRENDIZ" -> "¡Hola$saludoNombre!"
        "EMPRENDEDOR" -> "Haz crecer tu negocio$saludoNombre"
        "INSTRUCTOR" -> "Tu espacio de enseñanza$saludoNombre"
        "ADMINISTRADOR" -> "Panel de administración$saludoNombre"
        else -> "¡Bienvenido$saludoNombre!"
    }
    val descripcion = when (rol) {
        "APRENDIZ" -> "Cursos claros, recetas guiadas y videos para aprender paso a paso."
        "EMPRENDEDOR" -> "Aprende nuevas técnicas y encuentra ingredientes para tu emprendimiento."
        "INSTRUCTOR" -> "Prepara cursos y comparte técnicas con quienes están aprendiendo."
        "ADMINISTRADOR" -> "Organiza la oferta de formación y explora los productos Master Martini."
        else -> "Aprende, emprende y crece con Master Martini."
    }
    val imagenHero = when (rol) {
        "EMPRENDEDOR" -> R.drawable.foto_croissants_pexels
        "INSTRUCTOR" -> R.drawable.foto_pasteleria_pexels
        "ADMINISTRADOR" -> R.drawable.foto_pasteleria_pexels
        else -> R.drawable.foto_chocolate_pexels
    }
    val atajos = (when (rol) {
        "APRENDIZ" -> listOf(
            AtajoInicio("Explorar cursos", "Clases, recetas y videos paso a paso", R.drawable.ic_nav_explorar, "catalogo"),
            AtajoInicio("Mi aprendizaje", "Retoma tus cursos y revisa tu avance", R.drawable.ic_nav_cursos, "misCursos"),
            AtajoInicio("Recetas fáciles", "Preparaciones explicadas con claridad", R.drawable.ic_nav_cursos, "inspiracion"),
            AtajoInicio("Ingredientes", "Conoce los productos Master Martini", R.drawable.ic_nav_tienda, "tienda")
        )
        "EMPRENDEDOR" -> listOf(
            AtajoInicio("Aprender para mi negocio", "Técnicas que puedes aplicar y ofrecer", R.drawable.ic_nav_explorar, "catalogo"),
            AtajoInicio("Tienda de ingredientes", "Arma tu lista y consulta con ventas", R.drawable.ic_nav_tienda, "tienda"),
            AtajoInicio("Recetas para inspirarme", "Ideas para tu vitrina y tus clientes", R.drawable.ic_nav_cursos, "inspiracion"),
            AtajoInicio("Mis cursos", "Continúa donde quedaste", R.drawable.ic_nav_cursos, "misCursos")
        )
        "INSTRUCTOR" -> listOf(
            AtajoInicio("Gestionar cursos", "Crea y actualiza tus contenidos", R.drawable.ic_nav_cursos, "gestionarCursos"),
            AtajoInicio("Ver cursos", "Revisa el catálogo como aprendiz", R.drawable.ic_nav_explorar, "catalogo"),
            AtajoInicio("Biblioteca de recetas", "Consulta preparaciones y técnicas", R.drawable.ic_nav_cursos, "inspiracion"),
            AtajoInicio("Productos e ingredientes", "Relaciona tus clases con insumos", R.drawable.ic_nav_tienda, "tienda")
        )
        else -> listOf(
            AtajoInicio("Personas y perfiles", "Administra los accesos de la comunidad", R.drawable.ic_nav_personas, "usuariosAdmin"),
            AtajoInicio("Administrar formación", "Revisa y organiza los cursos", R.drawable.ic_nav_cursos, "gestionarCursos"),
            AtajoInicio("Consultas de productos", "Revisa solicitudes de contacto y listas", R.drawable.ic_nav_tienda, "solicitudesAdmin"),
            AtajoInicio("Productos Master Martini", "Explora las líneas de ingredientes", R.drawable.ic_nav_tienda, "tienda"),
            AtajoInicio("Catálogo de cursos", "Consulta la oferta visible para alumnos", R.drawable.ic_nav_explorar, "catalogo")
        )
    }) + AtajoInicio(
        "Comunidad",
        "Comparte tus resultados y conversa con otras personas",
        R.drawable.ic_nav_personas,
        "comunidad"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MarcaMasterMartini()

        AnimatedVisibility(
            visible = mostrarContenido,
            enter = fadeIn(animationSpec = tween(350)) +
                slideInVertically(initialOffsetY = { it / 18 }, animationSpec = tween(350))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = etiquetaRol,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(descripcion, style = MaterialTheme.typography.bodyLarge)
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CacaoOscuro)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(205.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = painterResource(imagenHero),
                            contentDescription = "Preparaciones de pastelería para aprender y emprender",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, CacaoOscuro.copy(alpha = 0.93f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Aprender también se disfruta", color = Color.White,
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Material visual, recetas simples y apoyo para tu negocio.",
                                color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                Text("¿Qué quieres hacer hoy?", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)

                atajos.forEachIndexed { index, atajo ->
                    val accion: () -> Unit = {
                        navController.navigate(atajo.ruta) { launchSingleTop = true }
                    }
                    if (index == 0) {
                        Button(
                            onClick = accion,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            FilaAtajo(atajo)
                        }
                    } else {
                        OutlinedButton(
                            onClick = accion,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            FilaAtajo(atajo)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Cerrar sesión", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun FilaAtajo(atajo: AtajoInicio) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
            Icon(
                painter = painterResource(atajo.icono),
                contentDescription = null,
                modifier = Modifier.padding(12.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(atajo.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(atajo.detalle, style = MaterialTheme.typography.bodyMedium)
        }
        Text("›", style = MaterialTheme.typography.headlineMedium)
    }
}
