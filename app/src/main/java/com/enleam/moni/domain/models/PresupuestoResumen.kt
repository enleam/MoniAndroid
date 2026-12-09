package com.enleam.moni.domain.models

data class PresupuestoResumen(

    val presupuestos: List<PresupuestoDetalle> =
        emptyList()

) {

    val cantidadPresupuestos: Int
        get() = presupuestos.size

    // Suma de los limites asignados
    val totalPresupuestadoCentimos: Long
        get() = presupuestos.fold(0L) { total, item ->

            Math.addExact(
                total,
                item.presupuesto.montoPresupuestadoCentimos
            )
        }

    // Suma de los gastos de categorias presupuestadas
    val totalGastadoCentimos: Long
        get() = presupuestos.fold(0L) { total, item ->

            Math.addExact(
                total,
                item.gastadoCentimos
            )
        }

    // Diferencia global
    val balanceCentimos: Long
        get() = totalPresupuestadoCentimos -
                totalGastadoCentimos

    val disponibleCentimos: Long
        get() = maxOf(balanceCentimos, 0L)

    val excedidoCentimos: Long
        get() = maxOf(-balanceCentimos, 0L)

    // Porcentaje global de consumo
    val porcentajeConsumido: Double
        get() = if (totalPresupuestadoCentimos > 0L) {

            totalGastadoCentimos.toDouble() /
                    totalPresupuestadoCentimos.toDouble() *
                    100.0

        } else {

            0.0
        }

    val progresoVisual: Float
        get() = (porcentajeConsumido / 100.0)
            .coerceIn(0.0, 1.0)
            .toFloat()

    val cantidadEnAdvertencia: Int
        get() = presupuestos.count {

            it.progreso.estado ==
                    EstadoPresupuesto.ADVERTENCIA
        }

    val cantidadAgotados: Int
        get() = presupuestos.count {

            it.progreso.estado ==
                    EstadoPresupuesto.AGOTADO
        }

    val cantidadExcedidos: Int
        get() = presupuestos.count {

            it.progreso.estado ==
                    EstadoPresupuesto.EXCEDIDO
        }
}