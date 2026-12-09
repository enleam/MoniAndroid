package com.enleam.moni.domain.models

data class DashboardDatos(

    val saldoAcumuladoCentimos: Long = 0L,

    val resumenMensual: ResumenMensual = ResumenMensual(),

    val movimientosRecientes: List<MovimientoConCategoria> =
        emptyList()
)