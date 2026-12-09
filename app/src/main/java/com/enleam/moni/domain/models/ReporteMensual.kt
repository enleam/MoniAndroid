package com.enleam.moni.domain.models

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

data class ReporteMensual(

    val periodo: YearMonth,

    val ingresosCentimos: Long = 0L,

    val gastosCentimos: Long = 0L,

    val cantidadIngresos: Int = 0,

    val cantidadGastos: Int = 0,

    val diasTranscurridos: Int = 0,

    val ingresosPorCategoria: List<ReporteCategoria> =
        emptyList(),

    val gastosPorCategoria: List<ReporteCategoria> =
        emptyList()

) {

    // Diferencia entre ingresos y gastos
    val balanceCentimos: Long
        get() = Math.subtractExact(
            ingresosCentimos,
            gastosCentimos
        )

    // Cantidad total de movimientos
    val cantidadMovimientos: Int
        get() = cantidadIngresos + cantidadGastos

    // Porcentaje de ingresos no gastados
    val tasaAhorro: Double?
        get() = if (ingresosCentimos > 0L) {

            balanceCentimos.toDouble() /
                    ingresosCentimos.toDouble() *
                    100.0

        } else {

            null
        }

    // Porcentaje de ingresos utilizados en gastos
    val porcentajeGastos: Double?
        get() = if (ingresosCentimos > 0L) {

            gastosCentimos.toDouble() /
                    ingresosCentimos.toDouble() *
                    100.0

        } else {

            null
        }

    // Promedio diario de gastos
    val gastoDiarioPromedioCentimos: Long
        get() = if (diasTranscurridos > 0) {

            BigDecimal.valueOf(gastosCentimos)
                .divide(
                    BigDecimal.valueOf(
                        diasTranscurridos.toLong()
                    ),
                    0,
                    RoundingMode.HALF_UP
                )
                .longValueExact()

        } else {

            0L
        }

    // Categoria en la que mas se gasto
    val categoriaMayorGasto: ReporteCategoria?
        get() = gastosPorCategoria.maxByOrNull {
            it.montoCentimos
        }

    // Principal fuente de ingresos
    val categoriaMayorIngreso: ReporteCategoria?
        get() = ingresosPorCategoria.maxByOrNull {
            it.montoCentimos
        }

    // Determinar si existen movimientos
    val tieneMovimientos: Boolean
        get() = cantidadMovimientos > 0
}