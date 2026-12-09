package com.enleam.moni.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.ResumenMensual
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

import com.enleam.moni.domain.models.MovimientoConCategoria

@Dao
interface MovimientoDao {

    // Registrar movimiento
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(
        movimiento: MovimientoEntity
    ): Long

    // Obtener movimientos de un periodo
    @Query("""
        SELECT * FROM movimientos
        WHERE usuarioId = :usuarioId
        AND activo = 1
        AND fecha >= :fechaInicio
        AND fecha < :fechaFin
        ORDER BY fecha DESC, movimientoId DESC
    """)
    fun obtenerPorPeriodo(
        usuarioId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate
    ): Flow<List<MovimientoEntity>>

    // Obtener movimientos por periodo y tipo
    @Query("""
        SELECT * FROM movimientos
        WHERE usuarioId = :usuarioId
        AND activo = 1
        AND tipo = :tipo
        AND fecha >= :fechaInicio
        AND fecha < :fechaFin
        ORDER BY fecha DESC, movimientoId DESC
    """)
    fun obtenerPorPeriodoYTipo(
        usuarioId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate,
        tipo: TipoMovimiento
    ): Flow<List<MovimientoEntity>>

    // Obtener historial completo
    @Query("""
        SELECT * FROM movimientos
        WHERE usuarioId = :usuarioId
        AND activo = 1
        ORDER BY fecha DESC, movimientoId DESC
    """)
    fun obtenerHistorial(
        usuarioId: Long
    ): Flow<List<MovimientoEntity>>

    // Buscar movimiento especifico
    @Query("""
        SELECT * FROM movimientos
        WHERE movimientoId = :movimientoId
        AND usuarioId = :usuarioId
        AND activo = 1
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: Long,
        movimientoId: Long
    ): MovimientoEntity?

    // Actualizar movimiento
    @Query("""
        UPDATE movimientos
        SET categoriaId = :categoriaId,
            tipo = :tipo,
            montoCentimos = :montoCentimos,
            fecha = :fecha,
            descripcion = :descripcion,
            metodoPago = :metodoPago
        WHERE movimientoId = :movimientoId
        AND usuarioId = :usuarioId
        AND activo = 1
    """)
    suspend fun actualizar(
        usuarioId: Long,
        movimientoId: Long,
        categoriaId: Long,
        tipo: TipoMovimiento,
        montoCentimos: Long,
        fecha: LocalDate,
        descripcion: String?,
        metodoPago: String?
    ): Int

    // Eliminacion logica del movimiento
    @Query("""
        UPDATE movimientos
        SET activo = 0
        WHERE movimientoId = :movimientoId
        AND usuarioId = :usuarioId
        AND activo = 1
    """)
    suspend fun eliminar(
        usuarioId: Long,
        movimientoId: Long
    ): Int

    // Obtener resumen financiero de un periodo
    @Query("""
        SELECT
            COALESCE(SUM(
                CASE WHEN tipo = 'INGRESO'
                THEN montoCentimos ELSE 0 END
            ), 0) AS ingresosCentimos,

            COALESCE(SUM(
                CASE WHEN tipo = 'GASTO'
                THEN montoCentimos ELSE 0 END
            ), 0) AS gastosCentimos,

            COUNT(*) AS cantidadMovimientos

        FROM movimientos
        WHERE usuarioId = :usuarioId
        AND activo = 1
        AND fecha >= :fechaInicio
        AND fecha < :fechaFin
    """)
    fun obtenerResumenMensual(
        usuarioId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate
    ): Flow<ResumenMensual>

    // Obtener gastos de una categoria durante un periodo
    @Query("""
        SELECT COALESCE(SUM(montoCentimos), 0)
        FROM movimientos
        WHERE usuarioId = :usuarioId
        AND categoriaId = :categoriaId
        AND tipo = 'GASTO'
        AND activo = 1
        AND fecha >= :fechaInicio
        AND fecha < :fechaFin
    """)
    fun obtenerGastoPorCategoria(
        usuarioId: Long,
        categoriaId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate
    ): Flow<Long>

    // Obtener saldo acumulado hasta una fecha exclusiva
    @Query("""
        SELECT COALESCE(SUM(
            CASE
                WHEN tipo = 'INGRESO' THEN montoCentimos
                WHEN tipo = 'GASTO' THEN -montoCentimos
                ELSE 0
            END
        ), 0)
        FROM movimientos
        WHERE usuarioId = :usuarioId
        AND activo = 1
        AND fecha < :fechaFin
    """)
    fun obtenerSaldoAcumulado(
        usuarioId: Long,
        fechaFin: LocalDate
    ): Flow<Long>

    // Obtener los cinco movimientos mas recientes del periodo
    @Query("""
    SELECT
        m.*,
        c.nombre AS nombreCategoria,
        c.color AS colorCategoria

    FROM movimientos AS m

    INNER JOIN categorias AS c
        ON m.categoriaId = c.categoriaId
        AND m.usuarioId = c.usuarioId

    WHERE m.usuarioId = :usuarioId
    AND m.activo = 1
    AND m.fecha >= :fechaInicio
    AND m.fecha < :fechaFin

    ORDER BY m.fecha DESC, m.movimientoId DESC

    LIMIT 5
    """)
    fun obtenerMovimientosRecientes(
        usuarioId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate
    ): Flow<List<MovimientoConCategoria>>

    // Obtener movimientos de un periodo con su categoria
    @Query("""
    SELECT
        m.*,
        c.nombre AS nombreCategoria,
        c.color AS colorCategoria

    FROM movimientos AS m

    INNER JOIN categorias AS c
        ON m.categoriaId = c.categoriaId
        AND m.usuarioId = c.usuarioId

    WHERE m.usuarioId = :usuarioId
    AND m.activo = 1
    AND m.fecha >= :fechaInicio
    AND m.fecha < :fechaFin

    ORDER BY m.fecha DESC, m.movimientoId DESC
    """)
    fun obtenerMovimientosConCategoria(
        usuarioId: Long,
        fechaInicio: LocalDate,
        fechaFin: LocalDate
    ): Flow<List<MovimientoConCategoria>>
}