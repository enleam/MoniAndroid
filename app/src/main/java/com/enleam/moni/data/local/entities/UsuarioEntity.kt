package com.enleam.moni.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["nombreNormalizado"], unique = true)
    ]
)
data class UsuarioEntity(

    @PrimaryKey(autoGenerate = true)
    val usuarioId: Long = 0,

    val nombre: String,

    val nombreNormalizado: String,

    val passwordHash: String,

    val passwordSalt: String,

    val passwordIteraciones: Int,

    val fechaRegistro: Long = System.currentTimeMillis(),

    val activo: Boolean = true
)