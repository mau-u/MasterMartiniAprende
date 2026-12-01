package com.example.mastermartiniaprende.repository

import com.example.mastermartiniaprende.model.Curso

object CursoRepository {

    fun obtenerCursos(): List<Curso> {
        return listOf(
            Curso(
                id = 1,
                titulo = "Chocolate brillante",
                categoria = "Chocolatería",
                descripcion = "Aprende las técnicas básicas para trabajar con chocolate.",
                nivel = "Inicial",
                cantidadClases = 5
            ),
            Curso(
                id = 2,
                titulo = "Pastelería de vitrina",
                categoria = "Pastelería",
                descripcion = "Descubre cómo preparar y presentar productos de pastelería.",
                nivel = "Inicial",
                cantidadClases = 4
            ),
            Curso(
                id = 3,
                titulo = "Masas y bollería",
                categoria = "Panadería",
                descripcion = "Aprende los fundamentos de las masas y la bollería.",
                nivel = "Inicial",
                cantidadClases = 6
            ),
            Curso(
                id = 4,
                titulo = "Galletas decoradas para vender",
                categoria = "Pastelería",
                descripcion = "Prepara una masa pareja, corta piezas del mismo tamaño, hornéalas y decóralas para presentar o vender.",
                nivel = "Inicial",
                cantidadClases = 5,
                imagenKey = "por_agregar"
            ),
            Curso(
                id = 5,
                titulo = "Tartaletas y rellenos de vitrina",
                categoria = "Pastelería",
                descripcion = "Aprende a hornear bases crocantes, preparar crema pastelera y montar tartaletas de fruta.",
                nivel = "Inicial",
                cantidadClases = 5,
                imagenKey = "por_agregar"
            )
        )
    }
}
