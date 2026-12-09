package com.enleam.moni.domain.models

import java.time.LocalDate
import java.time.YearMonth

data class PresupuestoBorrador(

    val categoriaId: Long,

    val limiteCentimos: Long,

    val anio: Int = LocalDate.now().year,

    val mes: Int = LocalDate.now().monthValue

) {

    val periodo: YearMonth
        get() = YearMonth.of(anio, mes)

    // Validar los datos antes de guardar
    fun validar() {

        require(categoriaId > 0L) {
            "Selecciona una categoría"
        }

        require(limiteCentimos > 0L) {
            "El presupuesto debe ser mayor a cero"
        }

        require(mes in 1..12) {
            "Selecciona un mes válido"
        }

        require(anio in 1900..9999) {
            "Selecciona un año válido"
        }
    }
}