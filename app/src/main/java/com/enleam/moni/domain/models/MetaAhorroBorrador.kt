package com.enleam.moni.domain.models

import java.time.LocalDate

data class MetaAhorroBorrador(

    val nombre: String,

    val objetivoCentimos: Long,

    val fechaLimite: LocalDate? = null,

    val descripcion: String? = null

) {

    val nombreLimpio: String
        get() = nombre.trim()

    val descripcionLimpia: String?
        get() = descripcion
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    // Validar los datos de la meta
    fun validar() {

        require(nombreLimpio.length >= 2) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(nombreLimpio.length <= 80) {
            "El nombre no puede superar los 80 caracteres"
        }

        require(nombreLimpio.none { it.isISOControl() }) {
            "El nombre contiene caracteres no válidos"
        }

        require(objetivoCentimos > 0L) {
            "El monto objetivo debe ser mayor a cero"
        }

        require(
            (descripcionLimpia?.length ?: 0) <= 200
        ) {
            "La descripción no puede superar los 200 caracteres"
        }
    }

    // Validar una meta nueva
    fun validarCreacion(
        fechaActual: LocalDate = LocalDate.now()
    ) {

        validar()

        require(
            fechaLimite == null ||
                    !fechaLimite.isBefore(fechaActual)
        ) {
            "La fecha límite no puede ser anterior a hoy"
        }
    }
}