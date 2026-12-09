package com.enleam.moni.domain.models

import androidx.room.Embedded
import com.enleam.moni.data.local.entities.MovimientoEntity

data class MovimientoConCategoria(

    @Embedded
    val movimiento: MovimientoEntity,

    val nombreCategoria: String,

    val colorCategoria: String? = null
)