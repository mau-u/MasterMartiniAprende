package com.example.mastermartiniaprende.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.model.CatalogoProductosMasterMartini
import com.example.mastermartiniaprende.model.ProductoMasterMartini
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.network.SolicitudProductoRequest
import com.example.mastermartiniaprende.ui.components.MarcaMasterMartini
import com.example.mastermartiniaprende.viewmodel.TiendaViewModel

@Composable
fun TiendaScreen(viewModel: TiendaViewModel, perfil: Usuario?) {
    val context = LocalContext.current
    var busqueda by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todos") }
    var mostrarFormulario by remember { mutableStateOf(false) }
    var nombre by remember(perfil?.email) { mutableStateOf(perfil?.nombre.orEmpty()) }
    var correo by remember(perfil?.email) { mutableStateOf(perfil?.email.orEmpty()) }
    var telefono by remember { mutableStateOf("") }
    var tipoNegocio by remember(perfil?.tipoNegocio) { mutableStateOf(perfil?.tipoNegocio.orEmpty()) }
    var mensaje by remember { mutableStateOf("") }
    var errorFormulario by remember { mutableStateOf("") }
    val cantidadTotal = viewModel.unidadesEnLista
    val productosEnLista = CatalogoProductosMasterMartini.productos.filter {
        (viewModel.cantidades[it.id] ?: 0) > 0
    }
    val productosVisibles = CatalogoProductosMasterMartini.productos.filter { producto ->
        val coincideCategoria = categoriaSeleccionada == "Todos" || producto.categoria == categoriaSeleccionada
        val termino = busqueda.trim()
        val coincideBusqueda = termino.isBlank() || listOf(
            producto.nombre, producto.linea, producto.categoria, producto.descripcion
        ).any { it.contains(termino, ignoreCase = true) }
        coincideCategoria && coincideBusqueda
    }
    val totalReferencia = productosEnLista.sumOf { producto ->
        producto.precioReferencia * (viewModel.cantidades[producto.id] ?: 0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MarcaMasterMartini()

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tienda de ingredientes", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold)
            Text("Encuentra productos Master Martini para tus recetas y tu negocio.",
                style = MaterialTheme.typography.bodyLarge)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Una lista fácil para consultar", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(
                    if (cantidadTotal == 0) {
                        "Agrega los productos que te interesan. Revisa su precio referencial y luego envía tus datos para que podamos contactarte."
                    } else {
                        "Tu lista tiene $cantidadTotal ${if (cantidadTotal == 1) "producto" else "productos"}."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (productosEnLista.isNotEmpty()) {
                    productosEnLista.forEach { producto ->
                        val cantidad = viewModel.cantidades[producto.id] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$cantidad × ${producto.nombre}", modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer)
                            TextButton(onClick = { viewModel.quitar(producto.id) }) {
                                Text("Quitar")
                            }
                        }
                    }
                    Button(
                        onClick = { mostrarFormulario = true; errorFormulario = "" },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Continuar con mis productos") }
                    OutlinedButton(
                        onClick = viewModel::vaciarLista,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Vaciar mi lista") }
                }
            }
        }

        if (viewModel.mensajeSolicitud.value.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (viewModel.solicitudEnviada.value) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    viewModel.mensajeSolicitud.value,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            label = { Text("Buscar ingrediente o producto") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CatalogoProductosMasterMartini.categorias.forEach { categoria ->
                FilterChip(
                    selected = categoriaSeleccionada == categoria,
                    onClick = { categoriaSeleccionada = categoria },
                    label = { Text(categoria) }
                )
            }
        }

        Text("Productos para descubrir", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold)

        if (productosVisibles.isEmpty()) {
            Text("No encontramos productos con esa búsqueda. Prueba otra palabra o categoría.",
                style = MaterialTheme.typography.bodyLarge)
        } else {
            productosVisibles.forEach { producto ->
                TarjetaProductoMasterMartini(
                    producto = producto,
                    cantidad = viewModel.cantidades[producto.id] ?: 0,
                    onAgregar = { viewModel.agregar(producto.id) },
                    onQuitar = { viewModel.quitar(producto.id) },
                    onVerPrecio = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(producto.urlFuentePrecio)))
                    }
                )
            }
        }

        Text(
            "Precios de referencia tomados de tiendas chilenas y consultados el 1 de diciembre de 2026. Pueden cambiar según formato, impuestos, tienda y disponibilidad. Confirma el valor final antes de comprar.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (mostrarFormulario && productosEnLista.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { if (!viewModel.enviandoSolicitud.value) mostrarFormulario = false },
            title = { Text("Solicitar contacto") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Estos productos se incluirán en tu solicitud:", style = MaterialTheme.typography.bodyLarge)
                    productosEnLista.forEach { producto ->
                        val cantidad = viewModel.cantidades[producto.id] ?: 0
                        Text("$cantidad × ${producto.nombre} · ${producto.precioLabel}",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Total referencial: ${formatoPrecio(totalReferencia)}",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(nombre, { nombre = it }, label = { Text("Tu nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(correo, { correo = it }, label = { Text("Correo para contactarte") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono (opcional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(tipoNegocio, { tipoNegocio = it }, label = { Text("Tipo de negocio (opcional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(mensaje, { mensaje = it }, label = { Text("¿Qué necesitas saber? (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    if (errorFormulario.isNotBlank()) {
                        Text(errorFormulario, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !viewModel.enviandoSolicitud.value,
                    onClick = {
                        when {
                            nombre.isBlank() -> errorFormulario = "Escribe tu nombre para poder contactarte."
                            correo.isBlank() || !correo.contains('@') -> errorFormulario = "Revisa el correo que ingresaste."
                            else -> {
                                errorFormulario = ""
                                val detalle = productosEnLista.joinToString("\n") { producto ->
                                    "${viewModel.cantidades[producto.id] ?: 0} × ${producto.nombre} (${producto.precioLabel})"
                                }
                                viewModel.enviarSolicitud(
                                    SolicitudProductoRequest(
                                        nombre = nombre.trim(),
                                        correo = correo.trim(),
                                        telefono = telefono.trim().ifBlank { null },
                                        tipoNegocio = tipoNegocio.trim().ifBlank { null },
                                        productosSeleccionados = detalle,
                                        mensaje = mensaje.trim().ifBlank { null },
                                        subtotalReferencia = totalReferencia
                                    )
                                )
                                mostrarFormulario = false
                            }
                        }
                    }
                ) {
                    if (viewModel.enviandoSolicitud.value) CircularProgressIndicator()
                    else Text("Enviar solicitud")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarFormulario = false }, enabled = !viewModel.enviandoSolicitud.value) {
                    Text("Volver a la tienda")
                }
            }
        )
    }
}

@Composable
private fun TarjetaProductoMasterMartini(
    producto: ProductoMasterMartini,
    cantidad: Int,
    onAgregar: () -> Unit,
    onQuitar: () -> Unit,
    onVerPrecio: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Box {
                Image(
                    painter = androidx.compose.ui.res.painterResource(producto.imagenResId),
                    contentDescription = "Producto Master Martini: ${producto.nombre}",
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(
                        RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    ),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = producto.categoria.uppercase(),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(producto.linea, style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(producto.nombre, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold)
                Text(producto.precioLabel, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("Precio de referencia · ${producto.formato}", style = MaterialTheme.typography.labelLarge)
                TextButton(onClick = onVerPrecio) { Text("Ver fuente del precio") }
                Text(producto.descripcion, style = MaterialTheme.typography.bodyLarge)
                Text("Te puede servir para: ${producto.usoSugerido}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (cantidad == 0) {
                    Button(onClick = onAgregar, modifier = Modifier.fillMaxWidth()) {
                        Text("Agregar a mi lista")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = onQuitar, modifier = Modifier.weight(1f)) {
                            Text("− Quitar uno")
                        }
                        Button(onClick = onAgregar, modifier = Modifier.weight(1f)) {
                            Text("+ Agregar · $cantidad")
                        }
                    }
                }
            }
        }
    }
}

private fun formatoPrecio(valor: Int): String =
    "\$" + java.text.NumberFormat.getIntegerInstance(java.util.Locale.forLanguageTag("es-CL")).format(valor)
