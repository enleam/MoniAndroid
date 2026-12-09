package com.enleam.moni.domain.models

import java.time.LocalDate

data class MovimientoBorrador(

    val tipo: TipoMovimiento,

    val categoriaId: Long,

    val montoCentimos: Long,

    val fecha: LocalDate = LocalDate.now(),

    val descripcion: String? = null,

    val metodoPago: String? = null

) {

    // Validar los datos antes de guardar
    fun validar(
        fechaActual: LocalDate = LocalDate.now()
    ) {

        require(categoriaId > 0L) {
            "Selecciona una categoría"
        }

        require(montoCentimos > 0L) {
            "El monto debe ser mayor a cero"
        }

        require(!fecha.isAfter(fechaActual)) {
            "No puedes registrar movimientos con fechas futuras"
        }

        require(
            (descripcion?.trim()?.length ?: 0) <= 200
        ) {
            "La descripción no puede superar los 200 caracteres"
        }

        require(
            (metodoPago?.trim()?.length ?: 0) <= 50
        ) {
            "El método de pago no es válido"
        }
    }
}