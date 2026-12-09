package com.enleam.moni

import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.viewmodel.FiltroHistorial
import com.enleam.moni.viewmodel.HistorialUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HistorialUiStateTest {

    private val hoy = LocalDate.of(
        2026, 12, 9
    )

    private fun movimiento(

        id: Long,

        monto: Long,

        fecha: LocalDate,

        tipo: TipoMovimiento =
            TipoMovimiento.GASTO,

        categoria: String =
            "Alimentación",

        activo: Boolean = true

    ): MovimientoConCategoria {

        return MovimientoConCategoria(

            movimiento = MovimientoEntity(

                movimientoId = id,

                usuarioId = 1L,

                categoriaId = if (
                    tipo == TipoMovimiento.INGRESO
                ) {
                    1L
                } else {
                    2L
                },

                tipo = tipo,

                montoCentimos = monto,

                fecha = fecha,

                activo = activo
            ),

            nombreCategoria = categoria
        )
    }

    private val movimientos = listOf(

        // Ingreso de noviembre
        movimiento(

            id = 1L,

            monto = 50000L,

            fecha = LocalDate.of(2026, 11, 30),

            tipo = TipoMovimiento.INGRESO,

            categoria = "Sueldo"
        ),

        // Gasto de noviembre
        movimiento(

            id = 2L,

            monto = 3000L,

            fecha = LocalDate.of(2026, 11, 20)
        ),

        // Segundo gasto de noviembre
        movimiento(

            id = 3L,

            monto = 2000L,

            fecha = LocalDate.of(2026, 11, 20)
        ),

        // Ingreso del mes actual
        movimiento(

            id = 4L,

            monto = 150000L,

            fecha = LocalDate.of(2026, 12, 1),

            tipo = TipoMovimiento.INGRESO,

            categoria = "Sueldo"
        ),

        // Gasto de octubre
        movimiento(

            id = 5L,

            monto = 10000L,

            fecha = LocalDate.of(2026, 10, 31)
        ),

        // Gasto eliminado
        movimiento(

            id = 6L,

            monto = 5000L,

            fecha = LocalDate.of(2026, 11, 15),

            activo = false
        )
    )

    private val estado = HistorialUiState(

        cargando = false,

        fechaActual = hoy,

        periodo = YearMonth.of(2026, 11),

        movimientos = movimientos
    )

    // ==========================================
    // CONTROL DEL PERIODO
    // ==========================================

    @Test
    fun periodoInicialEsMesAnterior() {

        val inicial = HistorialUiState(
            fechaActual = hoy
        )

        assertEquals(

            YearMonth.of(2026, 11),

            inicial.periodo
        )
    }

    @Test
    fun ultimoMesNoPermiteAvanzar() {

        assertFalse(
            estado.puedeAvanzar
        )

        assertTrue(
            estado.puedeRetroceder
        )
    }

    @Test
    fun cambioDeAnioCorrecto() {

        val enero = HistorialUiState(

            fechaActual = LocalDate.of(
                2027, 1, 1
            )
        )

        assertEquals(

            YearMonth.of(2026, 12),

            enero.periodo
        )
    }

    @Test
    fun soloMovimientosDelPeriodoSeleccionado() {

        assertEquals(

            listOf(1L, 3L, 2L),

            estado.movimientosFiltrados.map {

                it.movimiento.movimientoId
            }
        )
    }

    @Test
    fun mesActualNoApareceEnHistorial() {

        val actual = estado.copy(

            periodo = YearMonth.of(2026, 12)
        )

        assertTrue(
            actual.movimientosValidos.isEmpty()
        )
    }

    // ==========================================
    // RESUMEN FINANCIERO
    // ==========================================

    @Test
    fun resumenHistoricoCorrecto() {

        assertEquals(

            50000L,

            estado.resumen.ingresosCentimos
        )

        assertEquals(

            5000L,

            estado.resumen.gastosCentimos
        )

        assertEquals(

            45000L,

            estado.resumen.balanceCentimos
        )

        assertEquals(

            3,

            estado.resumen.cantidadMovimientos
        )
    }

    // ==========================================
    // FILTROS
    // ==========================================

    @Test
    fun filtroIngresosCorrecto() {

        val ingresos = estado.copy(

            filtro = FiltroHistorial.INGRESOS
        )

        assertEquals(

            1,

            ingresos.cantidadFiltrada
        )

        assertEquals(

            TipoMovimiento.INGRESO,

            ingresos.movimientosFiltrados
                .single().movimiento.tipo
        )
    }

    @Test
    fun filtroGastosCorrecto() {

        val gastos = estado.copy(

            filtro = FiltroHistorial.GASTOS
        )

        assertEquals(

            2,

            gastos.cantidadFiltrada
        )

        assertTrue(

            gastos.movimientosFiltrados.all {

                it.movimiento.tipo ==
                        TipoMovimiento.GASTO
            }
        )
    }

    @Test
    fun filtroNoModificaResumenMensual() {

        val gastos = estado.copy(

            filtro = FiltroHistorial.GASTOS
        )

        assertEquals(

            estado.resumen,

            gastos.resumen
        )
    }

    // ==========================================
    // BUSCADOR
    // ==========================================

    @Test
    fun busquedaIgnoraMayusculasYTildes() {

        val buscado = estado.copy(

            busqueda = "ALIMENTACION"
        )

        assertEquals(

            2,

            buscado.cantidadFiltrada
        )
    }

    @Test
    fun busquedaPorFechaCorrecta() {

        val buscado = estado.copy(

            busqueda = "30/11/2026"
        )

        assertEquals(

            1L,

            buscado.movimientosFiltrados
                .single().movimiento.movimientoId
        )
    }

    @Test
    fun busquedaSinCoincidencias() {

        val buscado = estado.copy(

            busqueda = "Categoria inexistente"
        )

        assertEquals(

            0,

            buscado.cantidadFiltrada
        )

        assertEquals(

            3,

            buscado.cantidadTotal
        )
    }

    @Test
    fun busquedaYFiltroSeCombinan() {

        val buscado = estado.copy(

            filtro = FiltroHistorial.INGRESOS,

            busqueda = "Alimentación"
        )

        assertTrue(

            buscado.movimientosFiltrados.isEmpty()
        )
    }

    // ==========================================
    // AGRUPACION POR FECHA
    // ==========================================

    @Test
    fun movimientosAgrupadosCorrectamente() {

        val grupos = estado.movimientosAgrupados

        assertEquals(

            2,

            grupos.size
        )

        assertEquals(

            LocalDate.of(2026, 11, 30),

            grupos.keys.first()
        )

        assertEquals(

            2,

            grupos[LocalDate.of(2026, 11, 20)]
                ?.size ?: 0
        )
    }

    @Test
    fun mesSinMovimientos() {

        val vacio = estado.copy(

            periodo = YearMonth.of(2026, 9)
        )

        assertTrue(

            vacio.movimientosFiltrados.isEmpty()
        )

        assertEquals(

            0L,

            vacio.resumen.balanceCentimos
        )
    }
}