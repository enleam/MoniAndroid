package com.enleam.moni

import com.enleam.moni.domain.models.CategoriaBorrador
import com.enleam.moni.domain.models.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriaBorradorTest {

    private fun categoriaValida(): CategoriaBorrador {

        return CategoriaBorrador(
            nombre = "Gastos universitarios",
            tipo = TipoMovimiento.GASTO,
            color = "#6366F1"
        )
    }

    @Test
    fun categoriaValidaAceptada() {

        categoriaValida().validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun nombreVacioRechazado() {

        categoriaValida()
            .copy(nombre = "   ")
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun nombreDemasiadoCortoRechazado() {

        categoriaValida()
            .copy(nombre = "A")
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun nombreDemasiadoLargoRechazado() {

        categoriaValida()
            .copy(nombre = "A".repeat(51))
            .validar()
    }

    @Test
    fun espaciosExterioresEliminados() {

        val categoria = categoriaValida().copy(
            nombre = "  Transporte  "
        )

        categoria.validar()

        assertEquals(
            "Transporte",
            categoria.nombreLimpio
        )
    }

    @Test
    fun normalizacionDeNombresCorrecta() {

        val primero = CategoriaBorrador.normalizarNombre(
            "Transporte"
        )

        val segundo = CategoriaBorrador.normalizarNombre(
            "  TRANSPORTE  "
        )

        assertEquals(
            primero,
            segundo
        )
    }

    @Test
    fun colorMinusculaNormalizado() {

        val categoria = categoriaValida().copy(
            color = "#ff5733"
        )

        categoria.validar()

        assertEquals(
            "#FF5733",
            categoria.colorNormalizado
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun colorInvalidoRechazado() {

        categoriaValida()
            .copy(color = "#XYZ123")
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun colorIncompletoRechazado() {

        categoriaValida()
            .copy(color = "#123")
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun caracteresDeControlRechazados() {

        categoriaValida()
            .copy(nombre = "Gastos\nPersonales")
            .validar()
    }
}