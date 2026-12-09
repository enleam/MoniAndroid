package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.ReporteCalculadora
import com.enleam.moni.domain.models.ReporteMensual
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.MonedaUtils
import java.text.Normalizer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FiltroHistorial(val etiqueta: String) {

    TODOS("Todos"),
    INGRESOS("Ingresos"),
    GASTOS("Gastos")
}

data class HistorialUiState(

    val cargando: Boolean = true,

    val fechaActual: LocalDate = LocalDate.now(),

    val periodo: YearMonth =
        YearMonth.from(fechaActual).minusMonths(1),

    val movimientos: List<MovimientoConCategoria> =
        emptyList(),

    val filtro: FiltroHistorial =
        FiltroHistorial.TODOS,

    val busqueda: String = "",

    val error: String? = null

) {

    // Ultimo mes que puede consultarse
    val ultimoPeriodo: YearMonth
        get() = YearMonth.from(fechaActual)
            .minusMonths(1)

    val puedeAvanzar: Boolean
        get() = periodo < ultimoPeriodo

    val puedeRetroceder: Boolean
        get() = periodo > YearMonth.of(1900, 1)

    // Garantizar que solo se muestren movimientos
    // vigentes del periodo historico seleccionado
    val movimientosValidos: List<MovimientoConCategoria>
        get() = movimientos.filter { item ->

            val movimiento = item.movimiento

            movimiento.activo &&

                    periodo <= ultimoPeriodo &&

                    YearMonth.from(movimiento.fecha) ==
                    periodo
        }

    // Resumen completo del mes, independiente del filtro
    val resumen: ReporteMensual
        get() = ReporteCalculadora.calcularMensual(

            movimientos = movimientosValidos,

            periodo = periodo,

            fechaActual = fechaActual
        )

    // Aplicar filtros y buscador
    val movimientosFiltrados: List<MovimientoConCategoria>
        get() {

            val consulta = normalizarTexto(busqueda)

            return movimientosValidos

                .filter { item ->

                    when (filtro) {

                        FiltroHistorial.TODOS ->
                            true

                        FiltroHistorial.INGRESOS ->
                            item.movimiento.tipo ==
                                    TipoMovimiento.INGRESO

                        FiltroHistorial.GASTOS ->
                            item.movimiento.tipo ==
                                    TipoMovimiento.GASTO
                    }
                }

                .filter { item ->

                    if (consulta.isEmpty()) {

                        true

                    } else {

                        val movimiento = item.movimiento

                        val contenido = listOf(

                            item.nombreCategoria,

                            movimiento.descripcion.orEmpty(),

                            movimiento.fecha.format(
                                DateTimeFormatter.ofPattern(
                                    "dd/MM/yyyy"
                                )
                            ),

                            MonedaUtils.formatear(
                                movimiento.montoCentimos
                            ),

                            movimiento.tipo.name

                        ).joinToString(" ")

                        normalizarTexto(contenido)
                            .contains(consulta)
                    }
                }

                .sortedWith(

                    compareByDescending<MovimientoConCategoria> {

                        it.movimiento.fecha

                    }.thenByDescending {

                        it.movimiento.movimientoId
                    }
                )
        }

    // Agrupar los movimientos por fecha
    val movimientosAgrupados:
            Map<LocalDate, List<MovimientoConCategoria>>
        get() = movimientosFiltrados.groupBy {

            it.movimiento.fecha
        }

    val cantidadFiltrada: Int
        get() = movimientosFiltrados.size

    val cantidadTotal: Int
        get() = movimientosValidos.size

    val tieneFiltros: Boolean
        get() = filtro != FiltroHistorial.TODOS ||
                busqueda.isNotBlank()

    private fun normalizarTexto(
        texto: String
    ): String {

        return Normalizer.normalize(

            texto.trim().lowercase(Locale.ROOT),

            Normalizer.Form.NFD

        ).replace(

            Regex("\\p{M}+"),

            ""
        )
    }
}