package com.enleam.moni.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.enleam.moni.domain.models.EstadoMeta
import java.time.LocalDate

@Entity(
    tableName = "metas_ahorro",
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["usuarioId"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index(value = ["usuarioId"])
    ]
)
data class MetaAhorroEntity(

    @PrimaryKey(autoGenerate = true)
    val metaId: Long = 0,

    val usuarioId: Long,

    val nombre: String,

    val descripcion: String? = null,

    val montoObjetivoCentimos: Long,

    val montoActualCentimos: Long = 0,

    val fechaObjetivo: LocalDate? = null,

    val estado: EstadoMeta = EstadoMeta.ACTIVA,

    val activo: Boolean = true,

    val fechaRegistro: Long = System.currentTimeMillis()
)