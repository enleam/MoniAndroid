package com.enleam.moni.domain.models

import java.time.YearMonth

data class ReporteFinanciero(

    val mensual: ReporteMensual,

    val mesAnterior: ReporteMensual,

    val evolucionMensual: List<ReporteMensual> =
        emptyList()

) {

    val periodo: YearMonth
        get() = mensual.periodo

    // Diferencia de ingresos respecto al mes anterior
    val diferenciaIngresosCentimos: Long
        get() = Math.subtractExact(
            mensual.ingresosCentimos,
            mesAnterior.ingresosCentimos
        )

    // Diferencia de gastos respecto al mes anterior
    val diferenciaGastosCentimos: Long
        get() = Math.subtractExact(
            mensual.gastosCentimos,
            mesAnterior.gastosCentimos
        )

    // Diferencia del balance mensual
    val diferenciaBalanceCentimos: Long
        get() = Math.subtractExact(
            mensual.balanceCentimos,
            mesAnterior.balanceCentimos
        )

    // Variacion porcentual de ingresos
    val variacionIngresos: Double?
        get() = calcularVariacion(
            actual = mensual.ingresosCentimos,
            anterior = mesAnterior.ingresosCentimos
        )

    // Variacion porcentual de gastos
    val variacionGastos: Double?
        get() = calcularVariacion(
            actual = mensual.gastosCentimos,
            anterior = mesAnterior.gastosCentimos
        )

    private fun calcularVariacion(
        actual: Long,
        anterior: Long
    ): Double? {

        if (anterior == 0L) return null

        return (
                (actual.toDouble() - anterior.toDouble()) /
                        anterior.toDouble()
                ) * 100.0
    }
}