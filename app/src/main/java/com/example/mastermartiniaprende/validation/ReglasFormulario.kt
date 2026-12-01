package com.example.mastermartiniaprende.validation

data class ValidacionRegistro(
    val errorNombre: String?,
    val errorEmail: String?,
    val errorTipoNegocio: String?,
    val errorPassword: String?
) {
    val esValido: Boolean
        get() = errorNombre == null && errorEmail == null &&
            errorTipoNegocio == null && errorPassword == null
}

data class ValidacionLogin(val errorEmail: String?, val errorPassword: String?) {
    val esValido: Boolean get() = errorEmail == null && errorPassword == null
}

object ReglasFormulario {
    private val patronEmail = Regex("^[A-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?(?:\\.[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?)+$", RegexOption.IGNORE_CASE)

    fun registro(nombre: String, email: String, password: String, tipoNegocio: String): ValidacionRegistro =
        ValidacionRegistro(
            errorNombre = when {
                nombre.isBlank() -> "Ingresa tu nombre."
                nombre.trim().length < 2 -> "El nombre debe tener al menos 2 caracteres."
                else -> null
            },
            errorEmail = when {
                email.isBlank() -> "Ingresa tu correo electrónico."
                !patronEmail.matches(email.trim()) -> "Ingresa un correo válido."
                else -> null
            },
            errorTipoNegocio = if (tipoNegocio.isBlank()) "Ingresa tu tipo de negocio." else null,
            errorPassword = if (password.length < 8) "La contraseña debe tener al menos 8 caracteres." else null
        )

    fun login(email: String, password: String): ValidacionLogin = ValidacionLogin(
        errorEmail = when {
            email.isBlank() -> "Ingresa tu correo electrónico."
            !patronEmail.matches(email.trim()) -> "Ingresa un correo válido."
            else -> null
        },
        errorPassword = if (password.isBlank()) "Ingresa tu contraseña." else null
    )
}
