package com.enleam.moni.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.domain.models.EstadoMeta
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MetaAhorroDao {

    // Registrar meta de ahorro
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        meta: MetaAhorroEntity
    ): Long

    // Obtener todas las metas
    @Query("""
        SELECT * FROM metas_ahorro
        WHERE usuarioId = :usuarioId
        AND activo = 1
        ORDER BY fechaRegistro DESC
    """)
    fun obtenerMetas(
        usuarioId: Long
    ): Flow<List<MetaAhorroEntity>>

    // Obtener metas por estado
    @Query("""
        SELECT * FROM metas_ahorro
        WHERE usuarioId = :usuarioId
        AND estado = :estado
        AND activo = 1
        ORDER BY fechaRegistro DESC
    """)
    fun obtenerPorEstado(
        usuarioId: Long,
        estado: EstadoMeta
    ): Flow<List<MetaAhorroEntity>>

    // Obtener meta especifica
    @Query("""
        SELECT * FROM metas_ahorro
        WHERE metaId = :metaId
        AND usuarioId = :usuarioId
        AND activo = 1
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: Long,
        metaId: Long
    ): MetaAhorroEntity?

    // Actualizar datos de la meta
    @Query("""
        UPDATE metas_ahorro
        SET nombre = :nombre,
            descripcion = :descripcion,
            montoObjetivoCentimos = :montoObjetivoCentimos,
            fechaObjetivo = :fechaObjetivo,
            estado = CASE
                WHEN montoActualCentimos >= :montoObjetivoCentimos
                THEN 'COMPLETADA'
                ELSE 'ACTIVA'
            END
        WHERE metaId = :metaId
        AND usuarioId = :usuarioId
        AND activo = 1
        AND :montoObjetivoCentimos > 0
        AND :montoObjetivoCentimos >= montoActualCentimos
    """)
    suspend fun actualizar(
        usuarioId: Long,
        metaId: Long,
        nombre: String,
        descripcion: String?,
        montoObjetivoCentimos: Long,
        fechaObjetivo: LocalDate?
    ): Int

    // Agregar ahorro y actualizar el estado
    @Query("""
        UPDATE metas_ahorro
        SET montoActualCentimos = montoActualCentimos + :montoCentimos,
            estado = CASE
                WHEN montoActualCentimos + :montoCentimos
                    >= montoObjetivoCentimos
                THEN 'COMPLETADA'
                ELSE 'ACTIVA'
            END
        WHERE metaId = :metaId
        AND usuarioId = :usuarioId
        AND activo = 1
        AND :montoCentimos > 0
        AND :montoCentimos <=
        montoObjetivoCentimos - montoActualCentimos
    """)
    suspend fun agregarAhorro(
        usuarioId: Long,
        metaId: Long,
        montoCentimos: Long
    ): Int

    // Retirar parte del ahorro
    @Query("""
        UPDATE metas_ahorro
        SET montoActualCentimos = montoActualCentimos - :montoCentimos,
            estado = CASE
                WHEN montoActualCentimos - :montoCentimos
                    >= montoObjetivoCentimos
                THEN 'COMPLETADA'
                ELSE 'ACTIVA'
            END
        WHERE metaId = :metaId
        AND usuarioId = :usuarioId
        AND activo = 1
        AND :montoCentimos > 0
        AND montoActualCentimos >= :montoCentimos
    """)
    suspend fun retirarAhorro(
        usuarioId: Long,
        metaId: Long,
        montoCentimos: Long
    ): Int

    // Cancelar meta mediante eliminacion logica
    @Query("""
    UPDATE metas_ahorro
    SET activo = 0
    WHERE metaId = :metaId
    AND usuarioId = :usuarioId
    AND activo = 1
    """)
    suspend fun eliminar(
        usuarioId: Long,
        metaId: Long
    ): Int

    // Obtener todas las metas, incluyendo las canceladas
    @Query("""
    SELECT * FROM metas_ahorro
    WHERE usuarioId = :usuarioId
    ORDER BY fechaRegistro DESC, metaId DESC
    """)
    fun observarTodas(
        usuarioId: Long
    ): Flow<List<MetaAhorroEntity>>

    // Obtener el dinero reservado actualmente
    @Query("""
    SELECT COALESCE(SUM(montoActualCentimos), 0)
    FROM metas_ahorro
    WHERE usuarioId = :usuarioId
    AND activo = 1
    """)
    suspend fun obtenerTotalReservado(
        usuarioId: Long
    ): Long
}