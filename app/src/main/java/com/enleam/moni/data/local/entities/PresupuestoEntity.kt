package com.enleam.moni.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "presupuestos",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["usuarioId"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.NO_ACTION
        ),
        ForeignKey(
            entity = CategoriaEntity::class,
            parentColumns = ["usuarioId", "categoriaId"],
            childColumns = ["usuarioId", "categoriaId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(
            value = [
                "usuarioId",
                "categoriaId",
                "anio",
                "mes"
            ],
            unique = true
        ),
        Index(value = ["usuarioId", "anio", "mes"])
    ]
)
data class PresupuestoEntity(

    @PrimaryKey(autoGenerate = true)
    val presupuestoId: Long = 0,

    val usuarioId: Long,

    val categoriaId: Long,

    val anio: Int,

    val mes: Int,

    val montoPresupuestadoCentimos: Long,

    val activo: Boolean = true,

    val fechaRegistro: Long = System.currentTimeMillis()
)