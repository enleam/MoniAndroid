package com.enleam.moni.domain.models

import java.time.LocalDate

data class MetaAhorroProgreso(

    val objetivoCentimos: Long,

    val ahorradoCentimos: Long,

    val fechaLimite: LocalDate? = null

) {

    init {

        require(objetivoCentimos > 0L) {
            "El objetivo debe ser mayor a cero"
        }

        require(ahorradoCentimos >= 0L) {
            "El ahorro no puede ser negativo"
        }

        require(ahorradoCentimos <= objetivoCentimos) {
            "El ahorro no puede superar el objetivo"
        }
    }

    // Monto pendiente para alcanzar la meta
    val faltanteCentimos: Long
        get() = objetivoCentimos - ahorradoCentimos

    // Porcentaje de avance
    val porcentajeAvance: Double
        get() = ahorradoCentimos.toDouble() /
                objetivoCentimos.toDouble() * 100.0

    // Progreso visual entre 0 y 1
    val progresoVisual: Float
        get() = (
                ahorradoCentimos.toDouble() /
                        objetivoCentimos.toDouble()
                )
            .coerceIn(0.0, 1.0)
            .toFloat()

    // Determinar si se alcanzo el objetivo
    val completada: Boolean
        get() = ahorradoCentimos == objetivoCentimos

    // Determinar si la fecha limite fue superada
    fun estaVencida(
        fechaActual: LocalDate = LocalDate.now()
    ): Boolean {

        return !completada &&
                fechaLimite?.isBefore(fechaActual) == true
    }

    // Validar un nuevo aporte
    fun validarAporte(
        montoCentimos: Long,
        saldoDisponibleCentimos: Long
    ) {

        require(montoCentimos > 0L) {
            "El monto del ahorro debe ser mayor a cero"
        }

        require(!completada) {
            "La meta ya se encuentra completada"
        }

        require(montoCentimos <= faltanteCentimos) {
            "El monto supera lo que falta para completar la meta"
        }

        require(montoCentimos <= saldoDisponibleCentimos) {
            "No tienes suficiente saldo disponible"
        }
    }

    // Validar un retiro de ahorro
    fun validarRetiro(
        montoCentimos: Long
    ) {

        require(montoCentimos > 0L) {
            "El monto del retiro debe ser mayor a cero"
        }

        require(montoCentimos <= ahorradoCentimos) {
            "No puedes retirar más dinero del que has ahorrado"
        }
    }

    // Validar un cambio del monto objetivo
    fun validarNuevoObjetivo(
        nuevoObjetivoCentimos: Long
    ) {

        require(nuevoObjetivoCentimos > 0L) {
            "El objetivo debe ser mayor a cero"
        }

        require(
            nuevoObjetivoCentimos >= ahorradoCentimos
        ) {
            "El nuevo objetivo no puede ser menor al ahorro acumulado"
        }
    }
}