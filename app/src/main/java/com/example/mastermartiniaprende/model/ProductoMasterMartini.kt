package com.example.mastermartiniaprende.model

import com.example.mastermartiniaprende.R

data class ProductoMasterMartini(
    val id: Int,
    val nombre: String,
    val linea: String,
    val categoria: String,
    val descripcion: String,
    val usoSugerido: String,
    val imagenResId: Int,
    val formato: String,
    val precioReferencia: Int,
    val precioLabel: String,
    val fuentePrecio: String,
    val urlFuentePrecio: String
)

object CatalogoProductosMasterMartini {
    val productos = listOf(
        ProductoMasterMartini(
            id = 1,
            nombre = "Cobertura Caravella Dark",
            linea = "Caravella",
            categoria = "Chocolate",
            descripcion = "Chocolate sucedáneo para bañar, cubrir, rellenar y decorar preparaciones.",
            usoSugerido = "Ideal para tortas, galletas y fruta cubierta.",
            imagenResId = R.drawable.producto_master_caravella,
            formato = "1 kg",
            precioReferencia = 7990,
            precioLabel = "\$7.990 · 1 kg",
            fuentePrecio = "La Choli, precio publicado como referencia",
            urlFuentePrecio = "https://lacholi.cl/products/chocolate-caravella-dark-1kg"
        ),
        ProductoMasterMartini(
            id = 2,
            nombre = "Chocolate puro Ariba Dark 57%",
            linea = "Ariba",
            categoria = "Chocolate",
            descripcion = "Línea de chocolates puros disponible en distintos formatos y variedades.",
            usoSugerido = "Para bombonería, ganaches y trabajos de chocolatería.",
            imagenResId = R.drawable.producto_master_ariba,
            formato = "450 g",
            precioReferencia = 10590,
            precioLabel = "\$10.590 aprox. · 450 g",
            fuentePrecio = "Centro Abasto: $8.899 neto + IVA, cálculo referencial",
            urlFuentePrecio = "https://centroabasto.cl/sitio/REPOSTERIA/COBERTURAS/CHOCOLATE_ARIBA_DARK_57_CACAO_450G-REPO57575656/"
        ),
        ProductoMasterMartini(
            id = 3,
            nombre = "Crema vegetal Bravo Crem",
            linea = "Bravo Crem",
            categoria = "Cremas",
            descripcion = "Crema vegetal azucarada lista para batir, con sabor chantilly.",
            usoSugerido = "Para rellenos, decoración y terminaciones de pastelería.",
            imagenResId = R.drawable.producto_master_crema_bravo,
            formato = "1 litro",
            precioReferencia = 4250,
            precioLabel = "\$4.250 · 1 litro",
            fuentePrecio = "La Creación del Sabor, precio publicado como referencia",
            urlFuentePrecio = "https://www.lacreaciondelsabor.cl/brand/master-martini"
        ),
        ProductoMasterMartini(
            id = 4,
            nombre = "Margarina Gran Master Hoja",
            linea = "Gran Master",
            categoria = "Panadería",
            descripcion = "Margarina de hoja pensada para masas hojaldradas y masas danesas.",
            usoSugerido = "Para croissants, palmeras y otras masas laminadas.",
            imagenResId = R.drawable.producto_master_margarinas,
            formato = "1 kg",
            precioReferencia = 2990,
            precioLabel = "\$2.990 · 1 kg",
            fuentePrecio = "MaxTodo, precio publicado como referencia",
            urlFuentePrecio = "https://maxtodo.cl/catalogo2.php"
        ),
        ProductoMasterMartini(
            id = 5,
            nombre = "Polvo de hornear Delice",
            linea = "Delice",
            categoria = "Pastelería",
            descripcion = "Una opción de la línea de mezclas instantáneas para pastelería.",
            usoSugerido = "Para apoyar preparaciones horneadas; revisa la dosificación del envase.",
            imagenResId = R.drawable.producto_master_delice,
            formato = "500 g",
            precioReferencia = 2990,
            precioLabel = "\$2.990 · 500 g",
            fuentePrecio = "Amparo Repostería, precio publicado como referencia",
            urlFuentePrecio = "https://amparoreposteria.com/collections/polvos"
        )
    )

    val categorias = listOf("Todos", "Chocolate", "Cremas", "Panadería", "Pastelería")
}
