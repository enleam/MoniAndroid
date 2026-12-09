package com.enleam.moni.viewmodel

import com.enleam.moni.domain.models.DashboardDatos
import com.enleam.moni.domain.models.MetaAhorroResumen
import java.time.LocalDate

data class DashboardUiState(

    val cargando: Boolean = true,

    val fechaActual: LocalDate = LocalDate.now(),

    val datos: DashboardDatos? = null,

    val error: String? = null,

    val resumenMetas: MetaAhorroResumen? = null
)