
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.model.Usuario
import com.example.mastermartiniaprende.network.RecuperarResponse
import com.example.mastermartiniaprende.repository.AppRepository
import com.example.mastermartiniaprende.viewmodel.AuthViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AppRepository>()

    private val usuario = Usuario(
        nombre = "Ana Aprendiz",
        email = "aprendiz@demo.cl",
        tipoNegocio = "Pastelería",
        rol = "APRENDIZ"
    )

    @Test
    fun registroValidaDatosCorrectos() {
        val vm = AuthViewModel(repository)

        assertTrue(
            vm.validarRegistro(
                "Ana", "ana@demo.cl", "Clave123", "Pastelería"
            )
        )
    }

    @Test
    fun registroRechazaDatosIncorrectos() {
        val vm = AuthViewModel(repository)

        assertFalse(
            vm.validarRegistro("", "correo malo", "123", "")
        )

        assertNotNull(vm.errorNombreRegistro.value)
        assertNotNull(vm.errorEmailRegistro.value)
        assertNotNull(vm.errorPasswordRegistro.value)
        assertNotNull(vm.errorTipoNegocioRegistro.value)
    }

    @Test
    fun loginRechazaDatosInvalidosSinConsultarRepositorio() {
        val vm = AuthViewModel(repository)
        var resultado: Usuario? = usuario

        vm.login("correo malo", "") {
            resultado = it
        }

        assertNull(resultado)
        assertNotNull(vm.errorEmailLogin.value)
        assertNotNull(vm.errorPasswordLogin.value)

        coVerify(exactly = 0) {
            repository.iniciarSesion(any(), any())
        }
    }

    @Test
    fun loginExitosoActualizaLaSesion() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.iniciarSesion(
                    "aprendiz@demo.cl", "Clave123"
                )
            } returns usuario

            val vm = AuthViewModel(repository)
            var resultado: Usuario? = null

            vm.login("aprendiz@demo.cl", "Clave123") {
                resultado = it
            }

            advanceUntilIdle()

            assertEquals(usuario, resultado)
            assertEquals("aprendiz@demo.cl", vm.usuarioActual.value)
            assertEquals(usuario, vm.perfilActual.value)
            assertEquals("Inicio de sesión exitoso", vm.mensaje.value)
            assertFalse(vm.cargando.value)
        }

    @Test
    fun loginRechazadoMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.iniciarSesion(any(), any())
            } returns null

            val vm = AuthViewModel(repository)
            var resultado: Usuario? = usuario

            vm.login("ana@demo.cl", "Incorrecta") {
                resultado = it
            }

            advanceUntilIdle()

            assertNull(resultado)
            assertEquals(
                "Correo o contraseña incorrectos.",
                vm.mensaje.value
            )
            assertNull(vm.usuarioActual.value)
        }

    @Test
    fun registroExitosoGuardaElUsuario() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.registrarUsuario(
                    any(), any(), any(), any(),
                    any(), any(), any()
                )
            } returns true

            val vm = AuthViewModel(repository)
            var resultado = false

            vm.registrar(
                "Ana",
                "ana@demo.cl",
                "Clave123",
                "Pastelería"
            ) {
                resultado = it
            }

            advanceUntilIdle()

            assertTrue(resultado)
            assertEquals("Registro exitoso", vm.mensaje.value)
            assertFalse(vm.cargando.value)

            coVerify(exactly = 1) {
                repository.registrarUsuario(
                    "Ana", "ana@demo.cl", "Clave123",
                    "Pastelería", "EMPRENDEDOR", null, null
                )
            }
        }

    @Test
    fun registroIncorrectoNoConsultaRepositorio() {
        val vm = AuthViewModel(repository)
        var resultado = true

        vm.registrar("", "correo malo", "123", "") {
            resultado = it
        }

        assertFalse(resultado)
        assertEquals("Revisa los campos marcados.", vm.mensaje.value)

        coVerify(exactly = 0) {
            repository.registrarUsuario(
                any(), any(), any(), any(),
                any(), any(), any()
            )
        }
    }

    @Test
    fun cerrarSesionLimpiaLosDatosDelUsuario() {
        val vm = AuthViewModel(repository)

        vm.usuarioActual.value = usuario.email
        vm.perfilActual.value = usuario
        vm.mensaje.value = "Sesión iniciada"

        vm.cerrarSesion()

        assertNull(vm.usuarioActual.value)
        assertNull(vm.perfilActual.value)
        assertEquals("", vm.mensaje.value)
    }

    @Test
    fun restaurarSesionRecuperaElUsuario() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.obtenerUsuarioPorEmail(usuario.email)
            } returns usuario

            val vm = AuthViewModel(repository)
            var resultado: Usuario? = null

            vm.restaurarSesion(usuario.email) {
                resultado = it
            }

            advanceUntilIdle()

            assertEquals(usuario, resultado)
            assertEquals(usuario.email, vm.usuarioActual.value)
            assertEquals(usuario, vm.perfilActual.value)
            assertFalse(vm.cargando.value)
        }

    @Test
    fun recuperarPasswordGuardaCodigoDeDesarrollo() =
        runTest(mainDispatcherRule.dispatcher) {
            coEvery {
                repository.solicitarRecuperacion("ana@demo.cl")
            } returns RecuperarResponse(
                "Código enviado", "123456"
            )

            val vm = AuthViewModel(repository)
            var codigo: String? = null

            vm.solicitarRecuperacion("ana@demo.cl") {
                codigo = it
            }

            advanceUntilIdle()

            assertEquals("123456", codigo)
            assertEquals("123456", vm.codigoRecuperacionDesarrollo.value)
            assertEquals("Código enviado", vm.mensaje.value)
            assertFalse(vm.cargando.value)
        }


    @Test
    fun actualizarPerfilCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {

            val original = Usuario(
                nombre = "Ana",
                email = "ana@demo.cl",
                tipoNegocio = "Pastelería",
                rol = "APRENDIZ"
            )

            val actualizado = original.copy(
                nombre = "Ana María",
                tipoNegocio = "Chocolatería"
            )

            coEvery {
                repository.actualizarPerfil(any())
            } returns actualizado

            val vm = AuthViewModel(repository)
            vm.perfilActual.value = original

            var resultado = false

            vm.actualizarPerfil(
                " Ana María ",
                " Chocolatería ",
                null,
                null
            ) {
                resultado = it
            }

            advanceUntilIdle()

            assertTrue(resultado)
            assertEquals(actualizado, vm.perfilActual.value)
            assertEquals("Perfil actualizado.", vm.mensaje.value)
            assertFalse(vm.cargando.value)

            coVerify {
                repository.actualizarPerfil(
                    match { it.nombre == "Ana María" &&
                            it.tipoNegocio == "Chocolatería" }
                )
            }
        }

    @Test
    fun errorAlActualizarPerfilMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            val usuario = Usuario(
                "Ana", "ana@demo.cl",
                "Pastelería", rol = "APRENDIZ"
            )

            coEvery {
                repository.actualizarPerfil(any())
            } throws RuntimeException("Error")

            val vm = AuthViewModel(repository)
            vm.perfilActual.value = usuario

            var resultado = true

            vm.actualizarPerfil(
                "Ana María", "Chocolatería",
                null, null
            ) {
                resultado = it
            }

            advanceUntilIdle()

            assertFalse(resultado)
            assertEquals(
                "No se pudo guardar el perfil.",
                vm.mensaje.value
            )
            assertFalse(vm.cargando.value)
        }

    @Test
    fun actualizarPerfilSinUsuarioNoConsultaRepositorio() =
        runTest(mainDispatcherRule.dispatcher) {

            val vm = AuthViewModel(repository)

            vm.actualizarPerfil(
                "Ana", "Pastelería", null, null
            ) {}

            advanceUntilIdle()

            assertNull(vm.perfilActual.value)
            assertFalse(vm.cargando.value)

            coVerify(exactly = 0) {
                repository.actualizarPerfil(any())
            }
        }

    @Test
    fun restablecerPasswordCorrectamente() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.restablecerPassword(
                    "ana@demo.cl", "123456", "NuevaClave123"
                )
            } returns "Contraseña actualizada"

            val vm = AuthViewModel(repository)
            var resultado = false

            vm.restablecerPassword(
                "ana@demo.cl",
                "123456",
                "NuevaClave123"
            ) {
                resultado = it
            }

            advanceUntilIdle()

            assertTrue(resultado)
            assertEquals(
                "Contraseña actualizada",
                vm.mensaje.value
            )
            assertFalse(vm.cargando.value)
        }

    @Test
    fun errorAlRestablecerPasswordMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.restablecerPassword(any(), any(), any())
            } throws RuntimeException("Código inválido")

            val vm = AuthViewModel(repository)
            var resultado = true

            vm.restablecerPassword(
                "ana@demo.cl",
                "000000",
                "NuevaClave123"
            ) {
                resultado = it
            }

            advanceUntilIdle()

            assertFalse(resultado)
            assertTrue(
                vm.mensaje.value.contains("no es válido")
            )
            assertFalse(vm.cargando.value)
        }

    @Test
    fun errorAlSolicitarRecuperacionMuestraMensaje() =
        runTest(mainDispatcherRule.dispatcher) {

            coEvery {
                repository.solicitarRecuperacion(any())
            } throws RuntimeException("Sin conexión")

            val vm = AuthViewModel(repository)
            var codigo: String? = "123456"

            vm.solicitarRecuperacion("ana@demo.cl") {
                codigo = it
            }

            advanceUntilIdle()

            assertNull(codigo)
            assertNull(vm.codigoRecuperacionDesarrollo.value)
            assertTrue(vm.mensaje.value.contains("No se pudo"))
            assertFalse(vm.cargando.value)
        }

}
