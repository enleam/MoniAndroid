package com.enleam.moni.domain.models

import java.time.LocalDate
import java.time.YearMonth

object PresupuestoCalculadora {

    // Calcular gastos acumulados por categoria
    fun gastosPorCategoria(
        movimientos: List<MovimientoConCategoria>,
        periodo: YearMonth,
        fechaActual: LocalDate = LocalDate.now()
    ): Map<Long, Long> {

        val gastos = mutableMapOf<Long, Long>()

        movimientos.forEach { item ->

            val movimiento = item.movimiento

            val correspondeAlPeriodo =
                YearMonth.from(movimiento.fecha) == periodo

            if (
                movimiento.activo &&
                movimiento.tipo == TipoMovimiento.GASTO &&
                correspondeAlPeriodo &&
                !movimiento.fecha.isAfter(fechaActual)
            ) {

                val acumulado = gastos[
                    movimiento.categoriaId
                ] ?: 0L

                gastos[movimiento.categoriaId] =
                    Math.addExact(
                        acumulado,
                        movimiento.montoCentimos
                    )
            }
        }

        return gastos.toMap()
    }

    // Calcular el progreso de un presupuesto
    fun calcularProgreso(
        categoriaId: Long,
        limiteCentimos: Long,
        gastosPorCategoria: Map<Long, Long>
    ): PresupuestoProgreso {

        val gastado = gastosPorCategoria[
            categoriaId
        ] ?: 0L

        return PresupuestoProgreso(
            limiteCentimos = limiteCentimos,
            gastadoCentimos = gastado
        )
    }
}