package com.enleam.moni.domain.models

import java.time.LocalDate
import java.time.YearMonth

object ReporteCalculadora {

    // ==========================================
    // CALCULAR REPORTE DE UN MES
    // ==========================================

    fun calcularMensual(
        movimientos: List<MovimientoConCategoria>,
        periodo: YearMonth,
        fechaActual: LocalDate = LocalDate.now()
    ): ReporteMensual {

        // Considerar solo movimientos vigentes
        // del periodo solicitado
        val movimientosValidos = movimientos.filter { item ->

            val movimiento = item.movimiento

            movimiento.activo &&

                    YearMonth.from(movimiento.fecha) ==
                    periodo &&

                    !movimiento.fecha.isAfter(fechaActual)
        }

        // Separar ingresos y gastos
        val ingresos = movimientosValidos.filter {

            it.movimiento.tipo ==
                    TipoMovimiento.INGRESO
        }

        val gastos = movimientosValidos.filter {

            it.movimiento.tipo ==
                    TipoMovimiento.GASTO
        }

        // Calcular totales
        val totalIngresos = sumarMontos(ingresos)

        val totalGastos = sumarMontos(gastos)

        return ReporteMensual(

            periodo = periodo,

            ingresosCentimos = totalIngresos,

            gastosCentimos = totalGastos,

            cantidadIngresos = ingresos.size,

            cantidadGastos = gastos.size,

            diasTranscurridos = calcularDias(
                periodo = periodo,
                fechaActual = fechaActual
            ),

            ingresosPorCategoria = agruparCategorias(

                movimientos = ingresos,

                tipo = TipoMovimiento.INGRESO,

                totalCentimos = totalIngresos
            ),

            gastosPorCategoria = agruparCategorias(

                movimientos = gastos,

                tipo = TipoMovimiento.GASTO,

                totalCentimos = totalGastos
            )
        )
    }

    // ==========================================
    // CALCULAR EVOLUCION FINANCIERA
    // ==========================================

    fun calcularFinanciero(
        movimientos: List<MovimientoConCategoria>,
        periodo: YearMonth,
        fechaActual: LocalDate = LocalDate.now()
    ): ReporteFinanciero {

        require(
            periodo <= YearMonth.from(fechaActual)
        ) {
            "No se pueden consultar periodos futuros"
        }

        val evolucion = (5 downTo 0).map { meses ->

            val mes = periodo.minusMonths(
                meses.toLong()
            )

            calcularMensual(

                movimientos = movimientos,

                periodo = mes,

                fechaActual = fechaActual
            )
        }

        return ReporteFinanciero(

            mensual = evolucion.last(),

            mesAnterior = evolucion[
                evolucion.lastIndex - 1
            ],

            evolucionMensual = evolucion
        )
    }

    // ==========================================
    // AGRUPAR POR CATEGORIAS
    // ==========================================

    private fun agruparCategorias(
        movimientos: List<MovimientoConCategoria>,
        tipo: TipoMovimiento,
        totalCentimos: Long
    ): List<ReporteCategoria> {

        return movimientos

            .groupBy {

                it.movimiento.categoriaId
            }

            .map { (categoriaId, registros) ->

                val referencia = registros.first()

                ReporteCategoria(

                    categoriaId = categoriaId,

                    nombreCategoria =
                        referencia.nombreCategoria,

                    colorCategoria =
                        referencia.colorCategoria,

                    tipo = tipo,

                    montoCentimos =
                        sumarMontos(registros),

                    cantidadMovimientos =
                        registros.size,

                    totalTipoCentimos =
                        totalCentimos
                )
            }

            .sortedWith(

                compareByDescending<ReporteCategoria> {
                    it.montoCentimos
                }.thenBy {
                    it.nombreCategoria
                }
            )
    }

    // ==========================================
    // SUMAR IMPORTES
    // ==========================================

    private fun sumarMontos(
        movimientos: List<MovimientoConCategoria>
    ): Long {

        return movimientos.fold(0L) { total, item ->

            Math.addExact(
                total,
                item.movimiento.montoCentimos
            )
        }
    }

    // ==========================================
    // CALCULAR DIAS DEL PERIODO
    // ==========================================

    private fun calcularDias(
        periodo: YearMonth,
        fechaActual: LocalDate
    ): Int {

        val periodoActual =
            YearMonth.from(fechaActual)

        return when {

            periodo < periodoActual ->

                periodo.lengthOfMonth()

            periodo == periodoActual ->

                fechaActual.dayOfMonth

            else -> 0
        }
    }
}