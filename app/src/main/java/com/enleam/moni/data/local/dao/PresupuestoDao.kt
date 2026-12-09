package com.enleam.moni.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enleam.moni.data.local.entities.PresupuestoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PresupuestoDao {

    // Registrar presupuesto
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        presupuesto: PresupuestoEntity
    ): Long

    // Obtener presupuestos de un mes
    @Query("""
        SELECT * FROM presupuestos
        WHERE usuarioId = :usuarioId
        AND anio = :anio
        AND mes = :mes
        AND activo = 1
        ORDER BY presupuestoId DESC
    """)
    fun obtenerPorMes(
        usuarioId: Long,
        anio: Int,
        mes: Int
    ): Flow<List<PresupuestoEntity>>

    // Buscar presupuesto por ID
    @Query("""
        SELECT * FROM presupuestos
        WHERE usuarioId = :usuarioId
        AND presupuestoId = :presupuestoId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: Long,
        presupuestoId: Long
    ): PresupuestoEntity?

    // Buscar presupuesto existente de una categoria
    @Query("""
        SELECT * FROM presupuestos
        WHERE usuarioId = :usuarioId
        AND categoriaId = :categoriaId
        AND anio = :anio
        AND mes = :mes
        LIMIT 1
    """)
    suspend fun obtenerPorCategoriaYMes(
        usuarioId: Long,
        categoriaId: Long,
        anio: Int,
        mes: Int
    ): PresupuestoEntity?

    // Actualizar monto o reactivar presupuesto
    @Query("""
        UPDATE presupuestos
        SET montoPresupuestadoCentimos = :montoCentimos,
            activo = 1
        WHERE presupuestoId = :presupuestoId
        AND usuarioId = :usuarioId
    """)
    suspend fun actualizar(
        usuarioId: Long,
        presupuestoId: Long,
        montoCentimos: Long
    ): Int

    // Eliminacion logica
    @Query("""
        UPDATE presupuestos
        SET activo = 0
        WHERE presupuestoId = :presupuestoId
        AND usuarioId = :usuarioId
    """)
    suspend fun eliminar(
        usuarioId: Long,
        presupuestoId: Long
    ): Int
}