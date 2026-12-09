package com.enleam.moni

import com.enleam.moni.domain.models.MetaAhorroBorrador
import com.enleam.moni.domain.models.MetaAhorroProgreso
import com.enleam.moni.domain.models.SaldoAhorro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

class MetaAhorroTest {

    private val hoy = LocalDate.of(
        2026, 12, 8
    )

    private fun metaValida() =
        MetaAhorroBorrador(
            nombre = "Nueva laptop",
            objetivoCentimos = 350000L,
            fechaLimite = hoy.plusMonths(6)
        )

    private fun progresoValido() =
        MetaAhorroProgreso(
            objetivoCentimos = 350000L,
            ahorradoCentimos = 120000L
        )

    // ==========================================
    // VALIDACIONES DE LA META
    // ==========================================

    @Test
    fun metaValidaAceptada() {

        metaValida().validarCreacion(hoy)
    }

    @Test
    fun metaSinFechaLimiteAceptada() {

        metaValida()
            .copy(fechaLimite = null)
            .validarCreacion(hoy)
    }

    @Test(expected = IllegalArgumentException::class)
    fun nombreVacioRechazado() {

        metaValida()
            .copy(nombre = " ")
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun objetivoCeroRechazado() {

        metaValida()
            .copy(objetivoCentimos = 0L)
            .validar()
    }

    @Test(expected = IllegalArgumentException::class)
    fun fechaLimitePasadaRechazadaAlCrear() {

        metaValida()
            .copy(fechaLimite = hoy.minusDays(1))
            .validarCreacion(hoy)
    }

    // ==========================================
    // CALCULOS DE PROGRESO
    // ==========================================

    @Test
    fun progresoCalculadoCorrectamente() {

        val progreso = progresoValido()

        assertEquals(
            230000L,
            progreso.faltanteCentimos
        )

        assertEquals(
            34.2857,
            progreso.porcentajeAvance,
            0.001
        )

        assertFalse(progreso.completada)
    }

    @Test
    fun metaCompletadaCorrectamente() {

        val progreso = MetaAhorroProgreso(
            objetivoCentimos = 350000L,
            ahorradoCentimos = 350000L
        )

        assertTrue(progreso.completada)

        assertEquals(
            0L,
            progreso.faltanteCentimos
        )

        assertEquals(
            100.0,
            progreso.porcentajeAvance,
            0.001
        )

        assertEquals(
            1f,
            progreso.progresoVisual,
            0.001f
        )
    }

    @Test
    fun metaVencidaIdentificada() {

        val progreso = progresoValido().copy(
            fechaLimite = hoy.minusDays(1)
        )

        assertTrue(
            progreso.estaVencida(hoy)
        )
    }

    @Test
    fun metaCompletadaNoSeConsideraVencida() {

        val progreso = MetaAhorroProgreso(
            objetivoCentimos = 100000L,
            ahorradoCentimos = 100000L,
            fechaLimite = hoy.minusDays(1)
        )

        assertFalse(
            progreso.estaVencida(hoy)
        )
    }

    // ==========================================
    // APORTES Y RETIROS
    // ==========================================

    @Test
    fun aporteValidoAceptado() {

        progresoValido().validarAporte(
            montoCentimos = 50000L,
            saldoDisponibleCentimos = 100000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun aporteSuperiorAlSaldoRechazado() {

        progresoValido().validarAporte(
            montoCentimos = 50000L,
            saldoDisponibleCentimos = 20000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun aporteSuperiorAlFaltanteRechazado() {

        progresoValido().validarAporte(
            montoCentimos = 250000L,
            saldoDisponibleCentimos = 500000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun aporteCeroRechazado() {

        progresoValido().validarAporte(
            montoCentimos = 0L,
            saldoDisponibleCentimos = 100000L
        )
    }

    @Test
    fun retiroValidoAceptado() {

        progresoValido().validarRetiro(
            montoCentimos = 20000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun retiroSuperiorAlAhorroRechazado() {

        progresoValido().validarRetiro(
            montoCentimos = 150000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun objetivoInferiorAlAhorroRechazado() {

        progresoValido().validarNuevoObjetivo(
            nuevoObjetivoCentimos = 100000L
        )
    }

    // ==========================================
    // SALDO DISPONIBLE
    // ==========================================

    @Test
    fun saldoDisponibleCorrecto() {

        val saldo = SaldoAhorro(
            saldoAcumuladoCentimos = 200000L,
            reservadoCentimos = 85000L
        )

        assertEquals(
            115000L,
            saldo.saldoDisponibleCentimos
        )

        assertFalse(saldo.tieneDeficit)
    }

    @Test
    fun saldoConMultiplesMetas() {

        val saldo = SaldoAhorro.desdeReservas(

            saldoAcumuladoCentimos = 200000L,

            reservasCentimos = listOf(
                60000L,
                25000L
            )
        )

        assertEquals(
            85000L,
            saldo.reservadoCentimos
        )

        assertEquals(
            115000L,
            saldo.saldoDisponibleCentimos
        )
    }

    @Test
    fun saldoSinMetas() {

        val saldo = SaldoAhorro(
            saldoAcumuladoCentimos = 150000L
        )

        assertEquals(
            150000L,
            saldo.saldoDisponibleCentimos
        )

        assertEquals(
            0L,
            saldo.reservadoCentimos
        )
    }

    @Test
    fun saldoDisponibleNegativoDetectado() {

        val saldo = SaldoAhorro(
            saldoAcumuladoCentimos = 50000L,
            reservadoCentimos = 80000L
        )

        assertEquals(
            -30000L,
            saldo.saldoDisponibleCentimos
        )

        assertEquals(
            0L,
            saldo.disponibleParaAhorrarCentimos
        )

        assertTrue(saldo.tieneDeficit)
    }

    @Test
    fun retiroLiberaSaldoDisponible() {

        val saldoInicial = SaldoAhorro(
            saldoAcumuladoCentimos = 200000L,
            reservadoCentimos = 85000L
        )

        val saldoFinal = saldoInicial.copy(
            reservadoCentimos = 75000L
        )

        assertEquals(
            saldoInicial.saldoAcumuladoCentimos,
            saldoFinal.saldoAcumuladoCentimos
        )

        assertEquals(
            125000L,
            saldoFinal.saldoDisponibleCentimos
        )
    }

    @Test
    fun porcentajeReservadoCorrecto() {

        val saldo = SaldoAhorro(
            saldoAcumuladoCentimos = 200000L,
            reservadoCentimos = 85000L
        )

        assertEquals(
            42.5,
            saldo.porcentajeReservado,
            0.001
        )
    }
}