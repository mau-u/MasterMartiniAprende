package com.example.mastermartiniaprende.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.network.SolicitudProductoDto
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.viewmodel.AdminViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SolicitudesProductosScreen(viewModel: AdminViewModel) {
    LaunchedEffect(Unit) { viewModel.cargarSolicitudes() }
    val solicitudes = viewModel.solicitudes.value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MarcaMasterMartini()
                Text("Consultas de productos", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Revisa las listas que enviaron las personas y marca el seguimiento realizado.",
                    style = MaterialTheme.typography.bodyLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${solicitudes.count { it.estado == "PENDIENTE" }} pendientes",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = viewModel::cargarSolicitudes) { Text("Actualizar") }
                }
                if (viewModel.mensaje.value.isNotBlank()) {
                    Text(viewModel.mensaje.value, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        if (solicitudes.isEmpty()) {
            item { Text("Todavía no hay consultas recibidas.", style = MaterialTheme.typography.bodyLarge) }
        } else {
            items(solicitudes, key = { it.id }) { solicitud ->
                TarjetaSolicitudProducto(solicitud) {
                    val siguiente = if (solicitud.estado == "PENDIENTE") "CONTACTADA" else "CERRADA"
                    viewModel.actualizarEstadoSolicitud(solicitud, siguiente)
                }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitudProducto(solicitud: SolicitudProductoDto, onAvanzarEstado: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(solicitud.nombre, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = if (solicitud.estado == "PENDIENTE") MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(solicitud.estado.lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge)
                }
            }
            Text("Datos para responder", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Text(solicitud.correo, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val email = Uri.fromParts("mailto", solicitud.correo, null)
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SENDTO, email), "Escribir correo"))
                    }
                ) { Text("Escribir correo") }
                solicitud.telefono?.takeIf(String::isNotBlank)?.let { telefono ->
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(telefono)}"))) }
                    ) { Text("Llamar") }
                }
            }
            solicitud.tipoNegocio?.takeIf(String::isNotBlank)?.let { Text("Negocio: $it") }
            Text("Productos solicitados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(solicitud.productosSeleccionados, style = MaterialTheme.typography.bodyMedium)
            Text("Subtotal referencial: ${precio(solicitud.subtotalReferencia)}",
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold)
            solicitud.mensaje?.takeIf(String::isNotBlank)?.let {
                Text("Mensaje: $it", style = MaterialTheme.typography.bodyMedium)
            }
            if (solicitud.estado != "CERRADA") {
                Button(onClick = onAvanzarEstado, modifier = Modifier.fillMaxWidth()) {
                    Text(if (solicitud.estado == "PENDIENTE") "Marcar como contactada" else "Cerrar consulta")
                }
            }
        }
    }
}

private fun precio(valor: Int): String =
    "\$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor)
