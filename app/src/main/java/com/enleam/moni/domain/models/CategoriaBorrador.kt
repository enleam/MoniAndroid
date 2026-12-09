package com.enleam.moni.domain.models

import java.util.Locale

data class CategoriaBorrador(

    val nombre: String,

    val tipo: TipoMovimiento,

    val color: String = "#64748B"

) {

    val nombreLimpio: String
        get() = nombre.trim()

    val nombreNormalizado: String
        get() = normalizarNombre(nombre)

    val colorNormalizado: String
        get() = color.trim().uppercase(Locale.ROOT)

    // Validar los datos de la categoria
    fun validar() {

        require(nombreLimpio.length >= 2) {
            "El nombre debe tener al menos 2 caracteres"
        }

        require(nombreLimpio.length <= 50) {
            "El nombre no puede superar los 50 caracteres"
        }

        require(nombreLimpio.none { it.isISOControl() }) {
            "El nombre contiene caracteres no válidos"
        }

        require(
            colorNormalizado.matches(
                Regex("#[0-9A-F]{6}")
            )
        ) {
            "Selecciona un color válido"
        }
    }

    companion object {

        fun normalizarNombre(
            nombre: String
        ): String {

            return nombre.trim()
                .lowercase(Locale.ROOT)
        }
    }
}