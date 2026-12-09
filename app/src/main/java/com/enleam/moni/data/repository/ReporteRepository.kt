package com.enleam.moni.data.repository

import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.domain.models.ReporteCalculadora
import com.enleam.moni.domain.models.ReporteFinanciero
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

class ReporteRepository(

    database: MoniDatabase

) {

    private val movimientoRepository =
        MovimientoRepository(database)

    // ==========================================
    // OBSERVAR REPORTES FINANCIEROS
    // ==========================================

    fun observarReporte(
        usuarioId: Long,
        periodo: YearMonth = YearMonth.now(),
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<ReporteFinanciero> {

        require(usuarioId > 0L) {
            "El usuario no es válido"
        }

        require(
            periodo <= YearMonth.from(fechaActual)
        ) {
            "No se pueden consultar periodos futuros"
        }

        // Obtener los seis meses de analisis
        val periodos = (5 downTo 0).map { meses ->

            periodo.minusMonths(
                meses.toLong()
            )
        }

        // Crear una consulta observable por cada mes
        val consultas = periodos.map { mes ->

            movimientoRepository.observarMovimientosPorMes(

                usuarioId = usuarioId,

                anio = mes.year,

                mes = mes.monthValue
            )
        }

        // Combinar los movimientos de los seis meses
        return combine(consultas) { resultados ->

            val movimientos = resultados.flatMap {
                it
            }

            ReporteCalculadora.calcularFinanciero(

                movimientos = movimientos,

                periodo = periodo,

                fechaActual = fechaActual
            )
        }
    }
}