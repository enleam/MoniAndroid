package com.enleam.moni

import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.ReporteCalculadora
import com.enleam.moni.domain.models.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ReporteTest {

    private val hoy = LocalDate.of(
        2026, 12, 8
    )

    private val periodo = YearMonth.of(
        2026, 12
    )

    // Crear movimientos para las pruebas
    private fun movimiento(

        categoriaId: Long,

        monto: Long,

        tipo: TipoMovimiento = TipoMovimiento.GASTO,

        fecha: LocalDate = hoy,

        activo: Boolean = true

    ): MovimientoConCategoria {

        return MovimientoConCategoria(

            movimiento = MovimientoEntity(

                usuarioId = 1L,

                categoriaId = categoriaId,

                tipo = tipo,

                montoCentimos = monto,

                fecha = fecha,

                activo = activo
            ),

            nombreCategoria = when (categoriaId) {

                1L -> "Alimentación"

                2L -> "Transporte"

                3L -> "Compras"

                4L -> "Sueldo"

                else -> "Otros"
            }
        )
    }

    private val movimientos = listOf(

        // Ingreso de S/ 1500
        movimiento(
            categoriaId = 4L,
            monto = 150000L,
            tipo = TipoMovimiento.INGRESO
        ),

        // Gastos de alimentacion
        movimiento(
            categoriaId = 1L,
            monto = 7000L
        ),

        movimiento(
            categoriaId = 1L,
            monto = 5000L
        ),

        // Transporte
        movimiento(
            categoriaId = 2L,
            monto = 2500L
        ),

        // Compras
        movimiento(
            categoriaId = 3L,
            monto = 2000L
        ),

        // Gasto de noviembre
        movimiento(
            categoriaId = 1L,
            monto = 25000L,
            fecha = LocalDate.of(2026, 11, 30)
        ),

        // Ingreso de noviembre
        movimiento(
            categoriaId = 4L,
            monto = 100000L,
            tipo = TipoMovimiento.INGRESO,
            fecha = LocalDate.of(2026, 11, 1)
        ),

        // Gasto futuro
        movimiento(
            categoriaId = 1L,
            monto = 10000L,
            fecha = hoy.plusDays(1)
        ),

        // Gasto eliminado
        movimiento(
            categoriaId = 2L,
            monto = 5000L,
            activo = false
        )
    )

    private val reporte =
        ReporteCalculadora.calcularFinanciero(
            movimientos = movimientos,
            periodo = periodo,
            fechaActual = hoy
        )

    // ==========================================
    // INDICADORES FINANCIEROS
    // ==========================================

    @Test
    fun ingresosMensualesCorrectos() {

        assertEquals(
            150000L,
            reporte.mensual.ingresosCentimos
        )

        assertEquals(
            1,
            reporte.mensual.cantidadIngresos
        )
    }

    @Test
    fun gastosMensualesCorrectos() {

        assertEquals(
            16500L,
            reporte.mensual.gastosCentimos
        )

        assertEquals(
            4,
            reporte.mensual.cantidadGastos
        )
    }

    @Test
    fun balanceMensualCorrecto() {

        assertEquals(
            133500L,
            reporte.mensual.balanceCentimos
        )

        assertEquals(
            5,
            reporte.mensual.cantidadMovimientos
        )
    }

    @Test
    fun tasaAhorroCorrecta() {

        assertEquals(
            89.0,
            reporte.mensual.tasaAhorro ?: -1.0,
            0.001
        )

        assertEquals(
            11.0,
            reporte.mensual.porcentajeGastos ?: -1.0,
            0.001
        )
    }

    @Test
    fun gastoDiarioPromedioCorrecto() {

        assertEquals(
            8,
            reporte.mensual.diasTranscurridos
        )

        assertEquals(
            2063L,
            reporte.mensual.gastoDiarioPromedioCentimos
        )
    }

    // ==========================================
    // DISTRIBUCION POR CATEGORIAS
    // ==========================================

    @Test
    fun gastosAgrupadosCorrectamente() {

        val categorias =
            reporte.mensual.gastosPorCategoria

        assertEquals(
            3,
            categorias.size
        )

        assertEquals(
            12000L,
            categorias.first().montoCentimos
        )

        assertEquals(
            2,
            categorias.first().cantidadMovimientos
        )

        assertEquals(
            100.0,
            categorias.sumOf { it.porcentaje },
            0.001
        )
    }

    @Test
    fun categoriaMayorGastoCorrecta() {

        assertEquals(
            "Alimentación",
            reporte.mensual.categoriaMayorGasto
                ?.nombreCategoria
        )

        assertEquals(
            72.72727,
            reporte.mensual.categoriaMayorGasto
                ?.porcentaje ?: -1.0,
            0.001
        )

        assertEquals(
            "Sueldo",
            reporte.mensual.categoriaMayorIngreso
                ?.nombreCategoria
        )
    }

    // ==========================================
    // COMPARACION Y EVOLUCION
    // ==========================================

    @Test
    fun comparacionMesAnteriorCorrecta() {

        assertEquals(
            25000L,
            reporte.mesAnterior.gastosCentimos
        )

        assertEquals(
            30,
            reporte.mesAnterior.diasTranscurridos
        )

        assertEquals(
            -8500L,
            reporte.diferenciaGastosCentimos
        )

        assertEquals(
            -34.0,
            reporte.variacionGastos ?: 0.0,
            0.001
        )

        assertEquals(
            50.0,
            reporte.variacionIngresos ?: 0.0,
            0.001
        )
    }

    @Test
    fun evolucionIncluyeSeisMeses() {

        assertEquals(
            6,
            reporte.evolucionMensual.size
        )

        assertEquals(
            YearMonth.of(2026, 7),
            reporte.evolucionMensual.first().periodo
        )

        assertEquals(
            periodo,
            reporte.evolucionMensual.last().periodo
        )

        assertEquals(
            0L,
            reporte.evolucionMensual.first().gastosCentimos
        )
    }

    // ==========================================
    // CASOS ESPECIALES
    // ==========================================

    @Test
    fun reporteSinMovimientos() {

        val vacio =
            ReporteCalculadora.calcularFinanciero(

                movimientos = emptyList(),

                periodo = periodo,

                fechaActual = hoy
            )

        assertEquals(
            0L,
            vacio.mensual.balanceCentimos
        )

        assertFalse(
            vacio.mensual.tieneMovimientos
        )

        assertNull(
            vacio.mensual.tasaAhorro
        )

        assertNull(
            vacio.variacionGastos
        )

        assertTrue(
            vacio.mensual.gastosPorCategoria.isEmpty()
        )
    }

    @Test
    fun tasaAhorroNegativaCorrecta() {

        val resultado =
            ReporteCalculadora.calcularMensual(

                movimientos = listOf(

                    movimiento(
                        categoriaId = 4L,
                        monto = 100000L,
                        tipo = TipoMovimiento.INGRESO
                    ),

                    movimiento(
                        categoriaId = 1L,
                        monto = 120000L
                    )
                ),

                periodo = periodo,

                fechaActual = hoy
            )

        assertEquals(
            -20000L,
            resultado.balanceCentimos
        )

        assertEquals(
            -20.0,
            resultado.tasaAhorro ?: 0.0,
            0.001
        )
    }

    @Test
    fun cambioDeAnioCorrecto() {

        val resultado =
            ReporteCalculadora.calcularFinanciero(

                movimientos = listOf(

                    movimiento(
                        categoriaId = 1L,
                        monto = 5000L,
                        fecha = LocalDate.of(
                            2026, 12, 31
                        )
                    ),

                    movimiento(
                        categoriaId = 1L,
                        monto = 1000L,
                        fecha = LocalDate.of(
                            2027, 1, 1
                        )
                    )
                ),

                periodo = YearMonth.of(2027, 1),

                fechaActual = LocalDate.of(
                    2027, 1, 1
                )
            )

        assertEquals(
            1000L,
            resultado.mensual.gastosCentimos
        )

        assertEquals(
            5000L,
            resultado.mesAnterior.gastosCentimos
        )

        assertEquals(
            YearMonth.of(2026, 8),
            resultado.evolucionMensual.first().periodo
        )
    }
}