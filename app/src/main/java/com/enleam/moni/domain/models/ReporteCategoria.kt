package com.enleam.moni.domain.models

data class ReporteCategoria(

    val categoriaId: Long,

    val nombreCategoria: String,

    val colorCategoria: String? = null,

    val tipo: TipoMovimiento,

    val montoCentimos: Long,

    val cantidadMovimientos: Int,

    val totalTipoCentimos: Long

) {

    // Porcentaje respecto al total de ingresos o gastos
    val porcentaje: Double
        get() = if (totalTipoCentimos > 0L) {

            montoCentimos.toDouble() /
                    totalTipoCentimos.toDouble() *
                    100.0

        } else {

            0.0
        }
}