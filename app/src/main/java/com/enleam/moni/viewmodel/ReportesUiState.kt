package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.ReporteCategoria
import com.enleam.moni.domain.models.ReporteFinanciero
import com.enleam.moni.domain.models.TipoMovimiento
import java.time.LocalDate
import java.time.YearMonth

data class ReportesUiState(

    val cargando: Boolean = true,

    val fechaActual: LocalDate = LocalDate.now(),

    val periodo: YearMonth = YearMonth.from(fechaActual),

    val reporte: ReporteFinanciero? = null,

    val tipoDistribucion: TipoMovimiento =
        TipoMovimiento.GASTO,

    val error: String? = null

) {

    val esMesActual: Boolean
        get() = periodo == YearMonth.from(fechaActual)

    val puedeAvanzar: Boolean
        get() = periodo < YearMonth.from(fechaActual)

    val puedeRetroceder: Boolean
        get() = periodo > YearMonth.of(1900, 6)

    val categoriasDistribucion: List<ReporteCategoria>
        get() = when (tipoDistribucion) {

            TipoMovimiento.INGRESO ->
                reporte?.mensual?.ingresosPorCategoria
                    ?: emptyList()

            TipoMovimiento.GASTO ->
                reporte?.mensual?.gastosPorCategoria
                    ?: emptyList()
        }

    val totalDistribucionCentimos: Long
        get() = when (tipoDistribucion) {

            TipoMovimiento.INGRESO ->
                reporte?.mensual?.ingresosCentimos ?: 0L

            TipoMovimiento.GASTO ->
                reporte?.mensual?.gastosCentimos ?: 0L
        }

    val esPeriodoParcial: Boolean
        get() = esMesActual &&
                fechaActual.dayOfMonth < periodo.lengthOfMonth()
}