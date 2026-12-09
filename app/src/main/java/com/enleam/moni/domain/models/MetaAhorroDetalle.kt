package com.enleam.moni.domain.models

import com.enleam.moni.data.local.entities.MetaAhorroEntity
import java.time.LocalDate

data class MetaAhorroDetalle(

    val meta: MetaAhorroEntity

) {

    val progreso: MetaAhorroProgreso
        get() = MetaAhorroProgreso(

            objetivoCentimos =
                meta.montoObjetivoCentimos,

            ahorradoCentimos =
                meta.montoActualCentimos,

            fechaLimite =
                meta.fechaObjetivo
        )

    val estaCancelada: Boolean
        get() = !meta.activo

    val estaCompletada: Boolean
        get() = meta.activo &&
                meta.estado == EstadoMeta.COMPLETADA

    val estaEnProgreso: Boolean
        get() = meta.activo &&
                meta.estado == EstadoMeta.ACTIVA

    val estadoVisible: String
        get() = when {

            estaCancelada ->
                "Cancelada"

            estaCompletada ->
                "Completada"

            else ->
                "En progreso"
        }

    // Dinero que permanece reservado
    val reservadoCentimos: Long
        get() = if (meta.activo) {

            meta.montoActualCentimos

        } else {

            0L
        }

    // Comprobar si la meta supero su fecha limite
    fun estaVencida(
        fechaActual: LocalDate = LocalDate.now()
    ): Boolean {

        return estaEnProgreso &&
                progreso.estaVencida(fechaActual)
    }
}