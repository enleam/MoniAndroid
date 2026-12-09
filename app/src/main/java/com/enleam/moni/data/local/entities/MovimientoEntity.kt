package com.enleam.moni.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.enleam.moni.domain.models.TipoMovimiento
import java.time.LocalDate

@Entity(
    tableName = "movimientos",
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
        Index(value = ["usuarioId", "fecha"]),
        Index(value = ["usuarioId", "categoriaId"])
    ]
)
data class MovimientoEntity(

    @PrimaryKey(autoGenerate = true)
    val movimientoId: Long = 0,

    val usuarioId: Long,

    val categoriaId: Long,

    val tipo: TipoMovimiento,

    val montoCentimos: Long,

    val fecha: LocalDate = LocalDate.now(),

    val descripcion: String? = null,

    val metodoPago: String? = null,

    val activo: Boolean = true,

    val fechaRegistro: Long = System.currentTimeMillis()
)