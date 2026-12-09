package com.enleam.moni.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.enleam.moni.domain.models.TipoMovimiento

@Entity(
    tableName = "categorias",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["usuarioId"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["usuarioId"]),
        Index(
            value = ["usuarioId", "categoriaId"],
            unique = true
        )
    ]
)
data class CategoriaEntity(

    @PrimaryKey(autoGenerate = true)
    val categoriaId: Long = 0,

    val usuarioId: Long,

    val nombre: String,

    val tipo: TipoMovimiento,

    val color: String = "#64748B",

    val activo: Boolean = true,

    val fechaRegistro: Long = System.currentTimeMillis()
)