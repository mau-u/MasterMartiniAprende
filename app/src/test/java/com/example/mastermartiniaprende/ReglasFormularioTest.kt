package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.validation.ReglasFormulario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasFormularioTest {
    @Test fun registroAceptaDatosValidosYEmailConEspaciosExternos() {
        val resultado = ReglasFormulario.registro("  Kevin  ", " kevin@ejemplo.cl ", "Clave123", "Pastelería")
        assertTrue(resultado.esValido)
    }

    @Test fun registroInformaCadaCampoObligatorioIncorrecto() {
        val resultado = ReglasFormulario.registro(" K ", "correo-invalido", "corta", " ")
        assertEquals("El nombre debe tener al menos 2 caracteres.", resultado.errorNombre)
        assertEquals("Ingresa un correo válido.", resultado.errorEmail)
        assertEquals("Ingresa tu tipo de negocio.", resultado.errorTipoNegocio)
        assertEquals("La contraseña debe tener al menos 8 caracteres.", resultado.errorPassword)
        assertTrue(!resultado.esValido)
    }

    @Test fun registroDistingueCamposVacios() {
        val resultado = ReglasFormulario.registro("", "", "", "")
        assertEquals("Ingresa tu nombre.", resultado.errorNombre)
        assertEquals("Ingresa tu correo electrónico.", resultado.errorEmail)
    }

    @Test fun loginValidaCorreoYContrasena() {
        val resultado = ReglasFormulario.login("no-es-email", "")
        assertEquals("Ingresa un correo válido.", resultado.errorEmail)
        assertEquals("Ingresa tu contraseña.", resultado.errorPassword)
        assertTrue(!resultado.esValido)
        assertTrue(ReglasFormulario.login("persona@ejemplo.cl", "clave").esValido)
    }
}
