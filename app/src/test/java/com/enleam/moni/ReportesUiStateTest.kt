package com.enleam.moni

import com.enleam.moni.domain.models.ReporteCategoria
import com.enleam.moni.domain.models.ReporteFinanciero
import com.enleam.moni.domain.models.ReporteMensual
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.viewmodel.ReportesUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ReportesUiStateTest {

    private val hoy = LocalDate.of(
        2026, 12, 9
    )

    private val periodo = YearMonth.from(hoy)

    private val categoriaIngreso = ReporteCategoria(

        categoriaId = 1L,

        nombreCategoria = "Sueldo",

        tipo = TipoMovimiento.INGRESO,

        montoCentimos = 150000L,

        cantidadMovimientos = 1,

        totalTipoCentimos = 150000L
    )

    private val categoriaGasto = ReporteCategoria(

        categoriaId = 2L,

        nombreCategoria = "Alimentación",

        tipo = TipoMovimiento.GASTO,

        montoCentimos = 12000L,

        cantidadMovimientos = 3,

        totalTipoCentimos = 16500L
    )

    private val reporteMensual = ReporteMensual(

        periodo = periodo,

        ingresosCentimos = 150000L,

        gastosCentimos = 16500L,

        cantidadIngresos = 1,

        cantidadGastos = 5,

        diasTranscurridos = 9,

        ingresosPorCategoria = listOf(
            categoriaIngreso
        ),

        gastosPorCategoria = listOf(
            categoriaGasto
        )
    )

    private val estado = ReportesUiState(

        cargando = false,

        fechaActual = hoy,

        periodo = periodo,

        reporte = ReporteFinanciero(

            mensual = reporteMensual,

            mesAnterior = ReporteMensual(
                periodo = periodo.minusMonths(1)
            )
        )
    )

    // ==========================================
    // CONTROL DEL PERIODO
    // ==========================================

    @Test
    fun mesActualIdentificadoCorrectamente() {

        assertTrue(
            estado.esMesActual
        )
    }

    @Test
    fun mesActualNoPermiteAvanzar() {

        assertFalse(
            estado.puedeAvanzar
        )

        assertTrue(
            estado.puedeRetroceder
        )
    }

    @Test
    fun mesAnteriorPermiteAvanzar() {

        val anterior = estado.copy(

            periodo = YearMonth.of(
                2026, 11
            )
        )

        assertFalse(
            anterior.esMesActual
        )

        assertTrue(
            anterior.puedeAvanzar
        )
    }

    @Test
    fun periodoParcialIdentificadoCorrectamente() {

        assertTrue(
            estado.esPeriodoParcial
        )

        assertFalse(

            estado.copy(

                periodo = YearMonth.of(2026, 11)

            ).esPeriodoParcial
        )
    }

    @Test
    fun ultimoDiaDelMesNoEsPeriodoParcial() {

        val ultimoDia = estado.copy(

            fechaActual = LocalDate.of(
                2026, 12, 31
            )
        )

        assertFalse(
            ultimoDia.esPeriodoParcial
        )
    }

    // ==========================================
    // FILTROS DE DISTRIBUCION
    // ==========================================

    @Test
    fun distribucionGastosCorrecta() {

        assertEquals(

            TipoMovimiento.GASTO,

            estado.tipoDistribucion
        )

        assertEquals(

            "Alimentación",

            estado.categoriasDistribucion
                .single().nombreCategoria
        )

        assertEquals(

            16500L,

            estado.totalDistribucionCentimos
        )
    }

    @Test
    fun distribucionIngresosCorrecta() {

        val ingresos = estado.copy(

            tipoDistribucion = TipoMovimiento.INGRESO
        )

        assertEquals(

            "Sueldo",

            ingresos.categoriasDistribucion
                .single().nombreCategoria
        )

        assertEquals(

            150000L,

            ingresos.totalDistribucionCentimos
        )
    }

    @Test
    fun cambiarDistribucionNoModificaReporte() {

        val ingresos = estado.copy(

            tipoDistribucion = TipoMovimiento.INGRESO
        )

        assertEquals(

            estado.reporte,

            ingresos.reporte
        )

        assertEquals(

            133500L,

            ingresos.reporte?.mensual?.balanceCentimos
        )
    }

    // ==========================================
    // ESTADO VACIO
    // ==========================================

    @Test
    fun estadoSinReporteNoTieneCategorias() {

        val vacio = ReportesUiState(

            cargando = false
        )

        assertTrue(
            vacio.categoriasDistribucion.isEmpty()
        )

        assertEquals(
            0L,
            vacio.totalDistribucionCentimos
        )
    }

    @Test
    fun periodoMinimoNoPermiteRetroceder() {

        val minimo = estado.copy(

            periodo = YearMonth.of(
                1900, 6
            )
        )

        assertFalse(
            minimo.puedeRetroceder
        )
    }
}