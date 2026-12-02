
package com.example.mastermartiniaprende

import com.example.mastermartiniaprende.model.CatalogoProductosMasterMartini
import org.junit.Assert.*
import org.junit.Test

class CatalogoProductosTest {

    @Test
    fun catalogoContieneCincoProductos() {
        assertEquals(5, CatalogoProductosMasterMartini.productos.size)
    }

    @Test
    fun productosTienenIdentificadoresUnicos() {
        val ids = CatalogoProductosMasterMartini.productos.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun productosTienenDatosCompletos() {
        CatalogoProductosMasterMartini.productos.forEach {
            assertTrue(it.nombre.isNotBlank())
            assertTrue(it.linea.isNotBlank())
            assertTrue(it.categoria.isNotBlank())
            assertTrue(it.descripcion.isNotBlank())
            assertTrue(it.formato.isNotBlank())
        }
    }

    @Test
    fun productosTienenPrecioPositivo() {
        CatalogoProductosMasterMartini.productos.forEach {
            assertTrue(it.precioReferencia > 0)
        }
    }

    @Test
    fun catalogoContieneCategorias() {
        val categorias = CatalogoProductosMasterMartini.categorias

        assertTrue(categorias.contains("Todos"))
        assertTrue(categorias.contains("Chocolate"))
        assertTrue(categorias.contains("Pastelería"))
        assertTrue(categorias.contains("Panadería"))
        assertTrue(categorias.contains("Cremas"))
    }
}
