package com.enleam.moni.domain.models

import com.enleam.moni.data.local.entities.PresupuestoEntity

data class PresupuestoDetalle(

    val presupuesto: PresupuestoEntity,

    val nombreCategoria: String,

    val colorCategoria: String? = null,

    val categoriaActiva: Boolean = true,

    val gastadoCentimos: Long = 0L

) {

    val progreso: PresupuestoProgreso
        get() = PresupuestoProgreso(

            limiteCentimos =
                presupuesto.montoPresupuestadoCentimos,

            gastadoCentimos = gastadoCentimos
        )
}