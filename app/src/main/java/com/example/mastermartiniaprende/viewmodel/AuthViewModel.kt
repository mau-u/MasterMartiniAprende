package com.example.mastermartiniaprende.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.validation.ReglasFormulario
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AppRepository
) : ViewModel() {

    var mensaje = mutableStateOf("")
    var usuarioActual = mutableStateOf<String?>(null)
    var perfilActual = mutableStateOf<Usuario?>(null)
    var cargando = mutableStateOf(false)
    var codigoRecuperacionDesarrollo = mutableStateOf<String?>(null)

    var errorNombreRegistro = mutableStateOf<String?>(null)
    var errorEmailRegistro = mutableStateOf<String?>(null)
    var errorTipoNegocioRegistro = mutableStateOf<String?>(null)
    var errorPasswordRegistro = mutableStateOf<String?>(null)

    var errorEmailLogin = mutableStateOf<String?>(null)
    var errorPasswordLogin = mutableStateOf<String?>(null)

    // Validaciones del formulario de registro
    fun validarRegistro(
        nombre: String,
        email: String,
        password: String,
        tipoNegocio: String
    ): Boolean {

        val resultado = ReglasFormulario.registro(nombre, email, password, tipoNegocio)
        errorNombreRegistro.value = resultado.errorNombre
        errorEmailRegistro.value = resultado.errorEmail
        errorTipoNegocioRegistro.value = resultado.errorTipoNegocio
        errorPasswordRegistro.value = resultado.errorPassword
        return resultado.esValido
    }

    // Registrar un usuario
    fun registrar(
        nombre: String,
        email: String,
        password: String,
        tipoNegocio: String,
        tamanioNegocio: String? = null,
        intereses: String? = null,
        rol: String = "EMPRENDEDOR",
        onResultado: (Boolean) -> Unit
    ) {
        mensaje.value = ""

        if (!validarRegistro(nombre, email, password, tipoNegocio)) {
            mensaje.value = "Revisa los campos marcados."
            onResultado(false)
            return
        }

        viewModelScope.launch {
            cargando.value = true

            try {
                val registrado = repository.registrarUsuario(
                    nombre = nombre,
                    email = email,
                    password = password,
                    tipoNegocio = tipoNegocio,
                    rol = rol,
                    tamanioNegocio = tamanioNegocio,
                    intereses = intereses
                )

                mensaje.value = if (registrado) {
                    "Registro exitoso"
                } else {
                    "El usuario ya existe"
                }

                onResultado(registrado)

            } catch (error: Exception) {
                mensaje.value =
                    "No se pudo guardar el registro. Intenta nuevamente."

                onResultado(false)

            } finally {
                cargando.value = false
            }
        }
    }

    // Inicio de sesión con validación de los campos
    fun login(
        email: String,
        password: String,
        onResultado: (Usuario?) -> Unit
    ) {
        mensaje.value = ""

        val validacion = ReglasFormulario.login(email, password)
        errorEmailLogin.value = validacion.errorEmail
        errorPasswordLogin.value = validacion.errorPassword

        if (
            !validacion.esValido
        ) {
            onResultado(null)
            return
        }

        viewModelScope.launch {
            cargando.value = true

            try {
                val usuario = repository.iniciarSesion(email, password)

                if (usuario != null) {
                    usuarioActual.value = usuario.email
                    perfilActual.value = usuario
                    mensaje.value = "Inicio de sesión exitoso"
                } else {
                    mensaje.value = "Correo o contraseña incorrectos."
                }

                onResultado(usuario)

            } catch (error: Exception) {
                mensaje.value =
                    "No se pudo iniciar sesión. Intenta nuevamente."

                onResultado(null)

            } finally {
                cargando.value = false
            }
        }
    }

    // Recuperar el usuario para restaurar una sesión existente
    fun restaurarSesion(
        email: String,
        onResultado: (Usuario?) -> Unit
    ) {
        viewModelScope.launch {
            cargando.value = true

            // CORRECCIÓN: declarar explícitamente el tipo
            val usuario: Usuario? = try {
                repository.obtenerUsuarioPorEmail(email)

            } catch (error: Exception) {
                mensaje.value = "No se pudo recuperar la sesión."
                null

            } finally {
                cargando.value = false
            }

            usuarioActual.value = usuario?.email
            perfilActual.value = usuario

            onResultado(usuario)
        }
    }

    // Cerrar sesión sin eliminar la cuenta guardada en Room
    fun cerrarSesion() {
        usuarioActual.value = null
        perfilActual.value = null
        mensaje.value = ""
    }

    fun actualizarPerfil(
        nombre: String,
        tipoNegocio: String,
        tamanioNegocio: String?,
        intereses: String?,
        onResultado: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            cargando.value = true
            try {
                val actual = perfilActual.value ?: return@launch
                val actualizado = repository.actualizarPerfil(actual.copy(
                    nombre = nombre.trim(),
                    tipoNegocio = tipoNegocio.trim(),
                    tamanioNegocio = tamanioNegocio?.trim(),
                    intereses = intereses?.trim()
                ))
                perfilActual.value = actualizado
                mensaje.value = "Perfil actualizado."
                onResultado(true)
            } catch (_: Exception) {
                mensaje.value = "No se pudo guardar el perfil."
                onResultado(false)
            } finally { cargando.value = false }
        }
    }

    fun solicitarRecuperacion(email: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            cargando.value = true
            codigoRecuperacionDesarrollo.value = null
            try {
                val respuesta = repository.solicitarRecuperacion(email)
                mensaje.value = respuesta.mensaje
                codigoRecuperacionDesarrollo.value = respuesta.codigoDesarrollo
                onResultado(respuesta.codigoDesarrollo)
            } catch (_: Exception) {
                mensaje.value = "No se pudo solicitar el código. Revisa la conexión con el servicio de usuarios."
                onResultado(null)
            } finally { cargando.value = false }
        }
    }

    fun restablecerPassword(email: String, codigo: String, nuevaPassword: String, onResultado: (Boolean) -> Unit) {
        viewModelScope.launch {
            cargando.value = true
            try {
                mensaje.value = repository.restablecerPassword(email, codigo, nuevaPassword)
                onResultado(true)
            } catch (_: Exception) {
                mensaje.value = "El código no es válido o no se pudo cambiar la contraseña."
                onResultado(false)
            } finally { cargando.value = false }
        }
    }
}
