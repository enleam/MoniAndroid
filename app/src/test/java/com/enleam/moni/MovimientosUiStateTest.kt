package com.enleam.moni

import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.FiltroMovimiento
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.viewmodel.MovimientosUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MovimientosUiStateTest {

    private val fecha = LocalDate.of(2026, 12, 8)

    private val movimientos = listOf(

        MovimientoConCategoria(

            movimiento = MovimientoEntity(

                movimientoId = 3L,

                usuarioId = 1L,

                categoriaId = 2L,

                tipo = TipoMovimiento.GASTO,

                montoCentimos = 2500L,

                fecha = fecha
            ),

            nombreCategoria = "Alimentación"
        ),

        MovimientoConCategoria(

            movimiento = MovimientoEntity(

                movimientoId = 2L,

                usuarioId = 1L,

                categoriaId = 3L,

                tipo = TipoMovimiento.GASTO,

                montoCentimos = 350L,

                fecha = fecha
            ),

            nombreCategoria = "Transporte"
        ),

        MovimientoConCategoria(

            movimiento = MovimientoEntity(

                movimientoId = 1L,

                usuarioId = 1L,

                categoriaId = 1L,

                tipo = TipoMovimiento.INGRESO,

                montoCentimos = 150000L,

                fecha = fecha.minusDays(3)
            ),

            nombreCategoria = "Sueldo"
        )
    )

    private val estado = MovimientosUiState(

        cargando = false,

        fechaActual = fecha,

        movimientos = movimientos
    )

    @Test
    fun filtroTodosMuestraTresMovimientos() {

        assertEquals(
            3,
            estado.movimientosFiltrados.size
        )
    }

    @Test
    fun filtroIngresosMuestraSoloIngresos() {

        val filtrado = estado.copy(
            filtro = FiltroMovimiento.INGRESOS
        )

        assertEquals(
            1,
            filtrado.movimientosFiltrados.size
        )

        assertTrue(
            filtrado.movimientosFiltrados.all {

                it.movimiento.tipo ==
                        TipoMovimiento.INGRESO
            }
        )
    }

    @Test
    fun filtroGastosMuestraSoloGastos() {

        val filtrado = estado.copy(
            filtro = FiltroMovimiento.GASTOS
        )

        assertEquals(
            2,
            filtrado.movimientosFiltrados.size
        )

        assertTrue(
            filtrado.movimientosFiltrados.all {

                it.movimiento.tipo ==
                        TipoMovimiento.GASTO
            }
        )
    }

    @Test
    fun resumenMensualCorrecto() {

        assertEquals(
            150000L,
            estado.resumen.ingresosCentimos
        )

        assertEquals(
            2850L,
            estado.resumen.gastosCentimos
        )

        assertEquals(
            147150L,
            estado.resumen.balanceCentimos
        )

        assertEquals(
            3L,
            estado.resumen.cantidadMovimientos
        )
    }

    @Test
    fun cambiarFiltroNoModificaResumen() {

        val filtrado = estado.copy(
            filtro = FiltroMovimiento.GASTOS
        )

        assertEquals(
            estado.resumen,
            filtrado.resumen
        )
    }

    @Test
    fun agrupacionPorFechaCorrecta() {

        assertEquals(
            2,
            estado.movimientosAgrupados.size
        )

        assertEquals(
            2,
            estado.movimientosAgrupados[fecha]?.size ?: 0
        )

        assertEquals(
            1,
            estado.movimientosAgrupados[
                fecha.minusDays(3)
            ]?.size ?: 0
        )
    }

    @Test
    fun estadoVacioTieneResumenEnCero() {

        val vacio = MovimientosUiState(
            cargando = false,
            movimientos = emptyList()
        )

        assertEquals(
            0L,
            vacio.resumen.ingresosCentimos
        )

        assertEquals(
            0L,
            vacio.resumen.gastosCentimos
        )

        assertEquals(
            0L,
            vacio.resumen.balanceCentimos
        )

        assertTrue(
            vacio.movimientosFiltrados.isEmpty()
        )
    }
}