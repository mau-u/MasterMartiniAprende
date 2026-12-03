package com.example.mastermartiniaprende.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mastermartiniaprende.R
import com.example.mastermartiniaprende.viewmodel.InspiracionViewModel

private data class RecetaGuiada(
    val titulo: String,
    val categoria: String,
    val tiempo: String,
    val resumen: String,
    val imagen: Int,
    val rendimiento: String,
    val utensilios: List<String>,
    val ingredientes: List<String>,
    val pasos: List<String>,
    val consejo: String
)

private val recetasGuiadas = listOf(
    RecetaGuiada(
        titulo = "Baño de chocolate brillante",
        categoria = "CHOCOLATERÍA",
        tiempo = "35 minutos",
        resumen = "Una cobertura lisa para terminar una torta y darle una presentación profesional.",
        imagen = R.drawable.resultado_chocolate,
        rendimiento = "Cubre una torta de 18 a 20 cm.",
        utensilios = listOf("Balanza", "Olla pequeña", "Bowl seco", "Espátula", "Rejilla"),
        ingredientes = listOf(
            "250 g de cobertura Caravella picada",
            "160 ml de crema neutra para cocinar",
            "15 g de mantequilla sin sal (opcional)"
        ),
        pasos = listOf(
            "Pesa 250 g de cobertura y pícalos en trozos pequeños. Deja la torta fría sobre una rejilla con una bandeja debajo.",
            "Calienta 160 ml de crema a fuego medio hasta que salga vapor y aparezcan burbujas pequeñas en los bordes; no la hiervas.",
            "Vierte la crema caliente sobre el chocolate, cubre el bowl y espera dos minutos para ablandarlo.",
            "Mezcla despacio desde el centro con círculos pequeños. Cuando se forme una emulsión lisa, amplía los círculos.",
            "Añade 15 g de mantequilla opcional y mezcla hasta integrarla. Evita batir para no incorporar burbujas.",
            "Espera a que la cobertura esté tibia y caiga en una cinta continua desde la espátula.",
            "Vierte en el centro de la torta y avanza hacia los bordes sin detenerte; deja escurrir y refrigera para que se afirme."
        ),
        consejo = "Si la mezcla se espesa antes de cubrir, entíbiala unos segundos y revuelve suavemente."
    ),
    RecetaGuiada(
        titulo = "Bizcocho esponjoso para vitrina",
        categoria = "PASTELERÍA",
        tiempo = "45 minutos",
        resumen = "Una base sencilla para rellenar, decorar y adaptar a los sabores de tu negocio.",
        imagen = R.drawable.pasteleria_bizcocho_base,
        rendimiento = "1 bizcocho de 20 cm, para 8 porciones.",
        utensilios = listOf("Balanza", "Bowl", "Batidora", "Tamiz", "Molde de 20 cm", "Rejilla"),
        ingredientes = listOf(
            "4 huevos a temperatura ambiente",
            "120 g de azúcar",
            "120 g de harina cernida",
            "1 cucharadita de esencia de vainilla (opcional)"
        ),
        pasos = listOf(
            "Precalienta el horno a 170 °C. Cubre la base de un molde de 20 cm con papel y engrasa apenas los bordes.",
            "Pesa los ingredientes y tamiza la harina dos veces para airearla y retirar grumos.",
            "Bate los 4 huevos con 120 g de azúcar durante 7 a 8 minutos hasta que estén pálidos y formen una cinta al caer.",
            "Agrega la vainilla opcional. Incorpora la harina en dos tandas con espátula y movimientos envolventes.",
            "Vierte la mezcla desde poca altura para no perder el aire y alisa suavemente la superficie.",
            "Hornea en el nivel medio durante 25 a 30 minutos. No abras el horno antes de los 20 minutos.",
            "Comprueba el centro con un palillo; si sale seco, deja reposar 10 minutos, desmolda y enfría sobre una rejilla."
        ),
        consejo = "Evita abrir el horno durante los primeros 20 minutos para que el bizcocho mantenga su volumen."
    ),
    RecetaGuiada(
        titulo = "Croissants de masa laminada",
        categoria = "PANADERÍA",
        tiempo = "3 horas aprox. con reposos",
        resumen = "Una guía inicial para practicar el amasado, los pliegues y el formado de bollería.",
        imagen = R.drawable.foto_croissants_pexels,
        rendimiento = "12 croissants medianos.",
        utensilios = listOf("Balanza", "Bowl", "Uslero", "Regla", "Cuchillo", "Bandeja", "Brocha"),
        ingredientes = listOf(
            "500 g de harina de fuerza",
            "260 ml de leche fría",
            "60 g de azúcar",
            "7 g de levadura seca",
            "1 huevo, 10 g de sal y 30 g de mantequilla blanda",
            "250 g de margarina para hojaldre Gran Master Hoja"
        ),
        pasos = listOf(
            "Mezcla harina, leche fría, azúcar, levadura, huevo y sal. Añade los 30 g de mantequilla blanda al final.",
            "Amasa de 8 a 10 minutos, forma un rectángulo, cúbrelo y refrigera 30 minutos.",
            "Aplana los 250 g de margarina entre papel hasta formar una lámina rectangular. Mantén masa y margarina frías y flexibles.",
            "Envuelve la margarina con la masa y sella los bordes para que no se escape durante los pliegues.",
            "Estira en un rectángulo largo y dóblalo en tres. Refrigera 20 minutos y repite el pliegue dos veces más.",
            "Estira a unos 4 mm, corta triángulos iguales y haz una pequeña muesca en la base de cada uno.",
            "Enrolla desde la base hacia la punta, acomoda en bandeja y fermenta hasta que se vean inflados, no más del doble.",
            "Pincela con huevo y hornea a 190 °C durante 15 a 18 minutos, hasta que estén dorados. Enfría sobre rejilla."
        ),
        consejo = "Mantén la masa y la margarina frías en cada pliegue. Si se ablandan, refrigera antes de continuar."
    ),
    RecetaGuiada(
        titulo = "Galletas decoradas para vender",
        categoria = "PASTELERÍA",
        tiempo = "1 hora y 30 minutos, más secado",
        resumen = "Masa estable, corte parejo y glaseado sencillo para presentar o vender por unidad.",
        imagen = R.drawable.foto_galletas_pexels,
        rendimiento = "18 a 22 galletas, según el tamaño del cortador.",
        utensilios = listOf("Balanza", "Bowl", "Uslero", "Cortadores", "Bandeja fría", "Manga pastelera", "Rejilla"),
        ingredientes = listOf(
            "250 g de harina", "125 g de mantequilla blanda", "100 g de azúcar", "1 huevo", "5 ml de vainilla",
            "3 g de polvo de hornear", "150 g de azúcar flor para glasear", "20 ml de agua o jugo de limón"
        ),
        pasos = listOf(
            "Bate la mantequilla con el azúcar solo hasta unir. Agrega el huevo y la vainilla y mezcla de nuevo.",
            "Tamiza harina, polvo de hornear y una pizca de sal. Incorpóralos en dos partes sin amasar de más.",
            "Aplana la masa en un disco, cúbrela y refrigera 30 minutos para que no se pegue al estirarla.",
            "Estira entre dos papeles hasta lograr 5 mm de grosor. Corta las figuras y pásalas a una bandeja fría.",
            "Refrigera las figuras 10 minutos y hornea a 170 °C durante 10 a 13 minutos, hasta que los bordes apenas doren.",
            "Deja enfriar 5 minutos en la bandeja y luego por completo sobre una rejilla antes de decorar.",
            "Mezcla azúcar flor con agua o limón de a poco hasta formar un glaseado que cubra el dorso de una cuchara.",
            "Delimita los bordes con glaseado más espeso, rellena el centro y deja secar varias horas antes de empacar."
        ),
        consejo = "Para vender, deja secar por completo, usa envases limpios y calcula el costo de ingredientes, envase y tiempo antes de fijar el precio."
    ),
    RecetaGuiada(
        titulo = "Tartaletas con crema pastelera y fruta",
        categoria = "PASTELERÍA",
        tiempo = "1 hora y 30 minutos, más enfriado",
        resumen = "Bases crocantes con crema cocida sin grumos y fruta fresca ordenada para vitrina.",
        imagen = R.drawable.foto_tartaletas_pexels,
        rendimiento = "6 tartaletas individuales de 8 a 10 cm.",
        utensilios = listOf("Balanza", "Bowl", "Moldes", "Uslero", "Olla", "Batidor", "Rejilla", "Manga pastelera"),
        ingredientes = listOf(
            "250 g de harina", "125 g de mantequilla fría", "80 g de azúcar flor", "1 huevo", "500 ml de leche",
            "4 yemas", "100 g de azúcar", "40 g de maicena", "5 ml de vainilla", "300 g de fruta fresca"
        ),
        pasos = listOf(
            "Mezcla harina y azúcar flor. Agrega mantequilla fría en cubos y frótala hasta obtener migas pequeñas.",
            "Añade el huevo y reúne la masa sin amasarla. Aplánala, cúbrela y refrigera 30 minutos.",
            "Estira a 3 mm, cubre seis moldes presionando las esquinas y pincha el fondo con un tenedor.",
            "Hornea a 175 °C con pesos durante 12 minutos; retíralos y hornea 5 a 8 minutos más hasta dorar. Enfría.",
            "Calienta la leche y la vainilla. Aparte, mezcla yemas, azúcar y maicena hasta que no queden grumos.",
            "Templa las yemas con un poco de leche caliente mientras bates. Devuelve todo a la olla y cocina revolviendo hasta espesar.",
            "Pasa la crema a un recipiente bajo, cubre con film tocando la superficie y refrigera hasta que esté fría.",
            "Rellena las bases frías, seca y corta la fruta, ordénala encima y conserva las tartaletas refrigeradas."
        ),
        consejo = "Monta cerca del momento de servir para que la base siga crocante. Mantén la crema refrigerada y registra la fecha de preparación."
    )
)

@Composable
fun InspiracionScreen(viewModel: InspiracionViewModel, onVolver: () -> Unit) {
    var recetaSeleccionada by remember { mutableStateOf<RecetaGuiada?>(null) }
    var mostrarBusquedaExterna by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onVolver) { Text("‹ Volver") }
        Text("Recetas para empezar", style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold)
        Text(
            "Preparaciones en español, con cantidades, pasos claros, fotos y consejos. Puedes abrir cada receta incluso sin internet.",
            style = MaterialTheme.typography.bodyLarge
        )

        recetasGuiadas.forEach { receta ->
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(receta.imagen),
                        contentDescription = "Fotografía de ${receta.titulo}",
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(
                            RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                        ),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(receta.categoria, style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(receta.titulo, style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        Text(receta.resumen, style = MaterialTheme.typography.bodyLarge)
                        Text("Tiempo estimado: ${receta.tiempo}", style = MaterialTheme.typography.labelLarge)
                        Text(receta.rendimiento, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { recetaSeleccionada = receta }, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver receta completa")
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { mostrarBusquedaExterna = !mostrarBusquedaExterna },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (mostrarBusquedaExterna) "Ocultar búsqueda internacional" else "Buscar recetas internacionales")
        }

        if (mostrarBusquedaExterna) {
            Text("Esta búsqueda usa internet. Las recetas de arriba siempre están disponibles en español.",
                style = MaterialTheme.typography.bodyMedium)
            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.busqueda.value,
                    onValueChange = { viewModel.busqueda.value = it },
                    label = { Text("Ingrediente o receta") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(onClick = viewModel::buscar, enabled = !viewModel.cargando.value) {
                    Text(if (viewModel.cargando.value) "Buscando" else "Buscar")
                }
            }
            if (viewModel.mensaje.value.isNotBlank()) {
                Text(viewModel.mensaje.value, color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium)
            }
            viewModel.recetas.value.forEach { receta ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(receta.nombre, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                        Text(listOfNotNull(receta.categoria, receta.origen).joinToString(" · "),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Text(receta.instrucciones.orEmpty(), maxLines = 6, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    recetaSeleccionada?.let { receta ->
        DialogoReceta(receta = receta, onCerrar = { recetaSeleccionada = null })
    }
}

@Composable
private fun DialogoReceta(receta: RecetaGuiada, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(receta.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(receta.imagen),
                    contentDescription = "Preparación terminada: ${receta.titulo}",
                    modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
                Text("Ingredientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                receta.ingredientes.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
                Text("Utensilios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                receta.utensilios.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
                Text("Rendimiento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(receta.rendimiento, style = MaterialTheme.typography.bodyLarge)
                Text("Preparación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                receta.pasos.forEachIndexed { index, paso ->
                    Text("${index + 1}. $paso", style = MaterialTheme.typography.bodyLarge)
                }
                Text("Consejo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(receta.consejo, style = MaterialTheme.typography.bodyLarge)
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Listo") } }
    )
}
