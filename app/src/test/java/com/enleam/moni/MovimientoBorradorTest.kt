package com.enleam.moni

import com.enleam.moni.domain.models.MovimientoBorrador
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.MonedaUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class MovimientoBorradorTest {

    private val hoy = LocalDate.of(2026, 12, 8)

    private fun movimientoValido(): MovimientoBorrador {

        return MovimientoBorrador(
            tipo = TipoMovimiento.GASTO,
            categoriaId = 1L,
            montoCentimos = 350L,
            fecha = hoy,
            descripcion = "Pasaje",
            metodoPago = "Efectivo"
        )
    }

    @Test
    fun movimientoValidoAceptado() {

        movimientoValido().validar(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun montoCeroRechazado() {

        movimientoValido()
            .copy(montoCentimos = 0L)
            .validar(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun montoNegativoRechazado() {

        movimientoValido()
            .copy(montoCentimos = -350L)
            .validar(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun categoriaInvalidaRechazada() {

        movimientoValido()
            .copy(categoriaId = 0L)
            .validar(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun fechaFuturaRechazada() {

        movimientoValido()
            .copy(fecha = hoy.plusDays(1))
            .validar(hoy)
    }

    @Test
    fun fechaAnteriorAceptada() {

        movimientoValido()
            .copy(fecha = hoy.minusMonths(1))
            .validar(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun descripcionDemasiadoLargaRechazada() {

        movimientoValido()
            .copy(descripcion = "A".repeat(201))
            .validar(hoy)
    }

    @Test
    fun conversionMonetariaExacta() {

        val centimos = MonedaUtils.solesACentimos(
            BigDecimal("125.50")
        )

        assertEquals(12550L, centimos)

        assertEquals(
            BigDecimal("125.50"),
            MonedaUtils.centimosASoles(centimos)
        )
    }

    @Test(expected = ArithmeticException::class)
    fun montoConDecimalesAdicionalesRechazado() {

        MonedaUtils.solesACentimos(
            BigDecimal("10.999")
        )
    }
}