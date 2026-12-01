package com.example.mastermartiniaprende.model

data class Usuario(
    val nombre: String,
    val email: String,
    val tipoNegocio: String = "",
    val tamanioNegocio: String? = null,
    val intereses: String? = null,
    val rol: String = "EMPRENDEDOR"
)
