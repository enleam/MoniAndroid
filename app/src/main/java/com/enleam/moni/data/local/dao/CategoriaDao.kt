package com.enleam.moni.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoriaDao {

    // Registrar categoria
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(categoria: CategoriaEntity): Long

    // Registrar varias categorias iniciales
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarTodas(
        categorias: List<CategoriaEntity>
    )

    // Obtener todas las categorias activas del usuario
    @Query("""
        SELECT * FROM categorias
        WHERE usuarioId = :usuarioId
        AND activo = 1
        ORDER BY tipo, nombre COLLATE NOCASE
    """)
    fun obtenerCategorias(
        usuarioId: Long
    ): Flow<List<CategoriaEntity>>

    // Obtener categorias por tipo
    @Query("""
        SELECT * FROM categorias
        WHERE usuarioId = :usuarioId
        AND tipo = :tipo
        AND activo = 1
        ORDER BY nombre COLLATE NOCASE
    """)
    fun obtenerPorTipo(
        usuarioId: Long,
        tipo: TipoMovimiento
    ): Flow<List<CategoriaEntity>>

    // Buscar categoria especifica
    @Query("""
        SELECT * FROM categorias
        WHERE categoriaId = :categoriaId
        AND usuarioId = :usuarioId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: Long,
        categoriaId: Long
    ): CategoriaEntity?

    // Actualizar categoria
    @Query("""
        UPDATE categorias
        SET nombre = :nombre,
            color = :color
        WHERE categoriaId = :categoriaId
        AND usuarioId = :usuarioId
        AND activo = 1
    """)
    suspend fun actualizar(
        usuarioId: Long,
        categoriaId: Long,
        nombre: String,
        color: String
    ): Int

    // Eliminacion logica
    @Query("""
        UPDATE categorias
        SET activo = 0
        WHERE categoriaId = :categoriaId
        AND usuarioId = :usuarioId
    """)
    suspend fun desactivar(
        usuarioId: Long,
        categoriaId: Long
    ): Int

    // Reactivar categoria
    @Query("""
        UPDATE categorias
        SET activo = 1
        WHERE categoriaId = :categoriaId
        AND usuarioId = :usuarioId
    """)
    suspend fun reactivar(
        usuarioId: Long,
        categoriaId: Long
    ): Int

    // Observar todas las categorias, activas e inactivas
    @Query("""
    SELECT * FROM categorias
    WHERE usuarioId = :usuarioId
    ORDER BY activo DESC, tipo, nombre COLLATE NOCASE
    """)
    fun observarTodas(
        usuarioId: Long
    ): Flow<List<CategoriaEntity>>

    // Obtener categorias de un tipo para validar duplicados
    @Query("""
    SELECT * FROM categorias
    WHERE usuarioId = :usuarioId
    AND tipo = :tipo
    """)
    suspend fun obtenerTodasPorTipo(
        usuarioId: Long,
        tipo: TipoMovimiento
    ): List<CategoriaEntity>

    // Obtener una categoria independientemente de su estado
    @Query("""
    SELECT * FROM categorias
    WHERE usuarioId = :usuarioId
    AND categoriaId = :categoriaId
    LIMIT 1
    """)
    suspend fun obtenerIncluidaInactiva(
        usuarioId: Long,
        categoriaId: Long
    ): CategoriaEntity?
}