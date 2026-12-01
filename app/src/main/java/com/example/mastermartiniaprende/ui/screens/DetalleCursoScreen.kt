package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.R
import com.example.mastermartiniaprende.model.Curso
import com.example.mastermartiniaprende.ui.components.IndicadorProgresoCurso
import com.example.mastermartiniaprende.ui.components.ReproductorVideoLocal
import com.example.mastermartiniaprende.viewmodel.CatalogoViewModel
import com.example.mastermartiniaprende.viewmodel.LeccionViewModel

@Composable
fun DetalleCursoScreen(
    curso: Curso,
    leccionViewModel: LeccionViewModel,
    catalogoViewModel: CatalogoViewModel,
    onLeccionClick: (Int) -> Unit,
    onVolver: () -> Unit,
    onResultadoClick: () -> Unit
) {
    LaunchedEffect(curso.id) {
        leccionViewModel.cargarLecciones(curso.id)
    }
    val lecciones = leccionViewModel.lecciones.value
    val progreso = catalogoViewModel.progresoCurso(curso)
    val leccionConVideo = lecciones.firstOrNull { it.videoResourceId != null }

    val imagenCurso: Int? = when (curso.imagenKey ?: curso.id.toString()) {
        "chocolate", "1" -> R.drawable.foto_chocolate_pexels
        "pasteleria", "2" -> R.drawable.foto_pasteleria_pexels
        "masas", "3" -> R.drawable.foto_croissants_pexels
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Detalle del curso",
            style = MaterialTheme.typography.headlineSmall
        )

        if (imagenCurso != null) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = imagenCurso),
                contentDescription = "Preparación del curso ${curso.titulo}",
                modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("La imagen de este curso se agregará más adelante.",
                        modifier = Modifier.padding(20.dp), style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = curso.categoria.uppercase(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(curso.titulo, style = MaterialTheme.typography.titleLarge)
                Text(curso.descripcion, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "${curso.cantidadClases} clases · Nivel ${curso.nivel}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        IndicadorProgresoCurso(
            curso = curso,
            clasesCompletadas = catalogoViewModel.cantidadClasesCompletadas(curso)
        )

        leccionConVideo?.let { leccionVideo ->
            Text(
                text = "Video incluido en este curso",
                style = MaterialTheme.typography.titleLarge
            )
            ReproductorVideoLocal(
                videoResourceId = leccionVideo.videoResourceId!!,
                imagenPortada = imagenCurso ?: R.drawable.foto_chocolate_pexels,
                titulo = "Demostración: ${leccionVideo.titulo}"
            )
        }
        Text(
            text = "Clases y recetas",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Abre una clase para ver sus ingredientes y la receta paso a paso.",
            style = MaterialTheme.typography.bodyLarge
        )

        lecciones.forEach { leccion ->
            val completada = catalogoViewModel.estaClaseCompletada(curso.id, leccion.numero)
            val imagenLeccion = leccion.imagenResourceId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLeccionClick(leccion.id) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (imagenLeccion != null) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(imagenLeccion),
                            contentDescription = "Imagen de ${leccion.titulo}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                        text = "RECETA ${leccion.numero}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(leccion.titulo, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${leccion.duracionMinutos} min · Ver ingredientes y preparación",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (completada) "Completada" else "Pendiente",
                        color = if (completada) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (progreso == 100) {
            Button(
                onClick = onResultadoClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Registrar mi resultado final")
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Volver al catálogo")
        }
    }
}
