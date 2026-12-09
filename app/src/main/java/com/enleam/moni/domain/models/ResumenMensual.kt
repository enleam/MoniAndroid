package com.enleam.moni.domain.models

data class ResumenMensual(

    val ingresosCentimos: Long = 0,

    val gastosCentimos: Long = 0,

    val cantidadMovimientos: Long = 0

) {

    val balanceCentimos: Long
        get() = ingresosCentimos - gastosCentimos
}