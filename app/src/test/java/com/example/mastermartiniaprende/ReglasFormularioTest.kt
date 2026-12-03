
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.validation.ReglasFormulario
import org.junit.Assert.*
import org.junit.Test

class ReglasFormularioTest {

    @Test
    fun registroAceptaDatosValidos() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", "mau@ejemplo.cl", "Clave123", "Pastelería"
        )

        assertTrue(resultado.esValido)
    }

    @Test
    fun registroRechazaNombreVacio() {
        val resultado = ReglasFormulario.registro(
            "", "mau@ejemplo.cl", "Clave123", "Pastelería"
        )

        assertEquals("Ingresa tu nombre.", resultado.errorNombre)
    }

    @Test
    fun registroRechazaNombreDemasiadoCorto() {
        val resultado = ReglasFormulario.registro(
            " A ", "mau@ejemplo.cl", "Clave123", "Pastelería"
        )

        assertEquals(
            "El nombre debe tener al menos 2 caracteres.",
            resultado.errorNombre
        )
    }

    @Test
    fun registroRechazaCorreoIncorrecto() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", "correo-invalido", "Clave123", "Pastelería"
        )

        assertEquals("Ingresa un correo válido.", resultado.errorEmail)
    }

    @Test
    fun registroAceptaCorreoConEspaciosExternos() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", " mau@ejemplo.cl ", "Clave123", "Pastelería"
        )

        assertNull(resultado.errorEmail)
    }

    @Test
    fun registroRechazaTipoNegocioVacio() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", "mau@ejemplo.cl", "Clave123", " "
        )

        assertEquals(
            "Ingresa tu tipo de negocio.",
            resultado.errorTipoNegocio
        )
    }

    @Test
    fun registroRechazaPasswordCorta() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", "mau@ejemplo.cl", "1234567", "Pastelería"
        )

        assertNotNull(resultado.errorPassword)
    }

    @Test
    fun registroAceptaPasswordDeOchoCaracteres() {
        val resultado = ReglasFormulario.registro(
            "Mauricio", "mau@ejemplo.cl", "12345678", "Pastelería"
        )

        assertNull(resultado.errorPassword)
    }

    @Test
    fun loginRechazaCorreoVacio() {
        val resultado = ReglasFormulario.login("", "Clave123")

        assertEquals(
            "Ingresa tu correo electrónico.",
            resultado.errorEmail
        )
    }

    @Test
    fun loginRechazaPasswordVacia() {
        val resultado = ReglasFormulario.login(
            "mau@ejemplo.cl", ""
        )

        assertEquals(
            "Ingresa tu contraseña.",
            resultado.errorPassword
        )
    }

    @Test
    fun loginAceptaDatosValidos() {
        val resultado = ReglasFormulario.login(
            "mau@ejemplo.cl", "Clave123"
        )

        assertTrue(resultado.esValido)
    }
}
