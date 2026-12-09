package com.enleam.moni.domain.models

enum class EstadoPresupuesto(
    val etiqueta: String
) {

    NORMAL("Dentro del presupuesto"),

    ADVERTENCIA("Por agotarse"),

    AGOTADO("Agotado"),

    EXCEDIDO("Excedido")
}

data class PresupuestoProgreso(

    val limiteCentimos: Long,

    val gastadoCentimos: Long

) {

    init {

        require(limiteCentimos > 0L) {
            "El límite debe ser mayor a cero"
        }

        require(gastadoCentimos >= 0L) {
            "El gasto no puede ser negativo"
        }
    }

    // Dinero que todavia puede utilizarse
    val disponibleCentimos: Long
        get() = maxOf(
            limiteCentimos - gastadoCentimos,
            0L
        )

    // Dinero gastado por encima del limite
    val excedidoCentimos: Long
        get() = maxOf(
            gastadoCentimos - limiteCentimos,
            0L
        )

    // Porcentaje real de consumo
    val porcentajeConsumido: Double
        get() = gastadoCentimos.toDouble() /
                limiteCentimos.toDouble() * 100.0

    // Progreso visual entre 0 y 1
    val progresoVisual: Float
        get() = (
                gastadoCentimos.toDouble() /
                        limiteCentimos.toDouble()
                )
            .coerceIn(0.0, 1.0)
            .toFloat()

    // Estado actual del presupuesto
    val estado: EstadoPresupuesto
        get() = when {

            gastadoCentimos > limiteCentimos ->
                EstadoPresupuesto.EXCEDIDO

            gastadoCentimos == limiteCentimos ->
                EstadoPresupuesto.AGOTADO

            gastadoCentimos >=
                    limiteCentimos - limiteCentimos / 5L ->
                EstadoPresupuesto.ADVERTENCIA

            else ->
                EstadoPresupuesto.NORMAL
        }
}