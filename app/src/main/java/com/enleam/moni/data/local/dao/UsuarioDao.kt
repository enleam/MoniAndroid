package com.enleam.moni.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enleam.moni.data.local.entities.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // Registrar un nuevo usuario
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    // Buscar usuario para iniciar sesion
    @Query("""
        SELECT * FROM usuarios
        WHERE nombreNormalizado = :nombreNormalizado
        AND activo = 1
        LIMIT 1
    """)
    suspend fun obtenerPorNombre(
        nombreNormalizado: String
    ): UsuarioEntity?

    // Obtener usuario por ID
    @Query("""
        SELECT * FROM usuarios
        WHERE usuarioId = :usuarioId
        AND activo = 1
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: Long
    ): UsuarioEntity?

    // Observar los datos del usuario
    @Query("""
        SELECT * FROM usuarios
        WHERE usuarioId = :usuarioId
        AND activo = 1
        LIMIT 1
    """)
    fun observarUsuario(
        usuarioId: Long
    ): Flow<UsuarioEntity?>

    // Verificar si existe el nombre de usuario
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM usuarios
            WHERE nombreNormalizado = :nombreNormalizado
        )
    """)
    suspend fun existeNombre(
        nombreNormalizado: String
    ): Boolean

    // Actualizar nombre del usuario
    @Query("""
        UPDATE usuarios
        SET nombre = :nombre,
            nombreNormalizado = :nombreNormalizado
        WHERE usuarioId = :usuarioId
        AND activo = 1
    """)
    suspend fun actualizarNombre(
        usuarioId: Long,
        nombre: String,
        nombreNormalizado: String
    ): Int

    // Actualizar contraseña protegida
    @Query("""
        UPDATE usuarios
        SET passwordHash = :passwordHash,
            passwordSalt = :passwordSalt,
            passwordIteraciones = :passwordIteraciones
        WHERE usuarioId = :usuarioId
        AND activo = 1
    """)
    suspend fun actualizarPassword(
        usuarioId: Long,
        passwordHash: String,
        passwordSalt: String,
        passwordIteraciones: Int
    ): Int
}