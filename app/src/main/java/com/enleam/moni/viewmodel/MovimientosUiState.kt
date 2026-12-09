package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.FiltroMovimiento
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.ResumenMensual
import com.enleam.moni.domain.models.TipoMovimiento
import java.time.LocalDate

data class MovimientosUiState(

    val cargando: Boolean = true,

    val fechaActual: LocalDate = LocalDate.now(),

    val movimientos: List<MovimientoConCategoria> =
        emptyList(),

    val filtro: FiltroMovimiento =
        FiltroMovimiento.TODOS,

    val error: String? = null

) {

    // Filtrar los movimientos mostrados en pantalla
    val movimientosFiltrados: List<MovimientoConCategoria>
        get() = when (filtro) {

            FiltroMovimiento.TODOS ->
                movimientos

            FiltroMovimiento.INGRESOS ->
                movimientos.filter {
                    it.movimiento.tipo ==
                            TipoMovimiento.INGRESO
                }

            FiltroMovimiento.GASTOS ->
                movimientos.filter {
                    it.movimiento.tipo ==
                            TipoMovimiento.GASTO
                }
        }

    // Calcular el resumen completo del mes
    val resumen: ResumenMensual
        get() {

            val ingresos = movimientos
                .filter {
                    it.movimiento.tipo ==
                            TipoMovimiento.INGRESO
                }
                .sumOf {
                    it.movimiento.montoCentimos
                }

            val gastos = movimientos
                .filter {
                    it.movimiento.tipo ==
                            TipoMovimiento.GASTO
                }
                .sumOf {
                    it.movimiento.montoCentimos
                }

            return ResumenMensual(

                ingresosCentimos = ingresos,

                gastosCentimos = gastos,

                cantidadMovimientos =
                    movimientos.size.toLong()
            )
        }

    // Agrupar movimientos por fecha
    val movimientosAgrupados:
            Map<LocalDate, List<MovimientoConCategoria>>
        get() = movimientosFiltrados.groupBy {

            it.movimiento.fecha
        }
}