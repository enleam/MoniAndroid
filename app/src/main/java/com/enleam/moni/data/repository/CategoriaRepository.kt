package com.enleam.moni.data.repository

import androidx.room.withTransaction
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.CategoriaBorrador
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.Flow

class CategoriaRepository(
    private val database: MoniDatabase
) {

    private val categoriaDao = database.categoriaDao()

    private val usuarioDao = database.usuarioDao()

    // ==========================================
    // CONSULTAS
    // ==========================================

    fun obtenerCategorias(
        usuarioId: Long
    ): Flow<List<CategoriaEntity>> {

        return categoriaDao.obtenerCategorias(usuarioId)
    }

    fun obtenerPorTipo(
        usuarioId: Long,
        tipo: TipoMovimiento
    ): Flow<List<CategoriaEntity>> {

        return categoriaDao.obtenerPorTipo(
            usuarioId,
            tipo
        )
    }

    fun observarTodas(
        usuarioId: Long
    ): Flow<List<CategoriaEntity>> {

        return categoriaDao.observarTodas(usuarioId)
    }

    suspend fun obtenerCategoria(
        usuarioId: Long,
        categoriaId: Long
    ): CategoriaEntity? {

        return categoriaDao.obtenerIncluidaInactiva(
            usuarioId,
            categoriaId
        )
    }

    // ==========================================
    // REGISTRAR CATEGORIA
    // ==========================================

    suspend fun registrar(
        usuarioId: Long,
        borrador: CategoriaBorrador
    ): Long {

        borrador.validar()

        return database.withTransaction {

            validarUsuario(usuarioId)

            validarNombreDisponible(
                usuarioId = usuarioId,
                tipo = borrador.tipo,
                nombre = borrador.nombreLimpio
            )

            categoriaDao.insertar(
                CategoriaEntity(

                    usuarioId = usuarioId,

                    nombre = borrador.nombreLimpio,

                    tipo = borrador.tipo,

                    color = borrador.colorNormalizado
                )
            )
        }
    }

    // ==========================================
    // ACTUALIZAR CATEGORIA
    // ==========================================

    suspend fun actualizar(
        usuarioId: Long,
        categoriaId: Long,
        nombre: String,
        color: String
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val categoria = obtenerCategoriaExistente(
                usuarioId,
                categoriaId
            )

            require(categoria.activo) {
                "Reactiva la categoría antes de editarla"
            }

            val borrador = CategoriaBorrador(
                nombre = nombre,
                tipo = categoria.tipo,
                color = color
            )

            borrador.validar()

            validarNombreDisponible(
                usuarioId = usuarioId,
                tipo = categoria.tipo,
                nombre = borrador.nombreLimpio,
                excluirCategoriaId = categoriaId
            )

            val filasActualizadas =
                categoriaDao.actualizar(

                    usuarioId = usuarioId,

                    categoriaId = categoriaId,

                    nombre = borrador.nombreLimpio,

                    color = borrador.colorNormalizado
                )

            check(filasActualizadas == 1) {
                "No se pudo actualizar la categoría"
            }
        }
    }

    // ==========================================
    // DESACTIVAR CATEGORIA
    // ==========================================

    suspend fun desactivar(
        usuarioId: Long,
        categoriaId: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val categoria = obtenerCategoriaExistente(
                usuarioId,
                categoriaId
            )

            require(categoria.activo) {
                "La categoría ya está desactivada"
            }

            val filasActualizadas =
                categoriaDao.desactivar(
                    usuarioId,
                    categoriaId
                )

            check(filasActualizadas == 1) {
                "No se pudo desactivar la categoría"
            }
        }
    }

    // ==========================================
    // REACTIVAR CATEGORIA
    // ==========================================

    suspend fun reactivar(
        usuarioId: Long,
        categoriaId: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val categoria = obtenerCategoriaExistente(
                usuarioId,
                categoriaId
            )

            require(!categoria.activo) {
                "La categoría ya se encuentra activa"
            }

            validarNombreDisponible(
                usuarioId = usuarioId,
                tipo = categoria.tipo,
                nombre = categoria.nombre,
                excluirCategoriaId = categoriaId
            )

            val filasActualizadas =
                categoriaDao.reactivar(
                    usuarioId,
                    categoriaId
                )

            check(filasActualizadas == 1) {
                "No se pudo reactivar la categoría"
            }
        }
    }

    // ==========================================
    // VALIDACIONES PRIVADAS
    // ==========================================

    private suspend fun validarUsuario(
        usuarioId: Long
    ) {

        require(
            usuarioDao.obtenerPorId(usuarioId) != null
        ) {
            "El usuario no está disponible"
        }
    }

    private suspend fun obtenerCategoriaExistente(
        usuarioId: Long,
        categoriaId: Long
    ): CategoriaEntity {

        return categoriaDao.obtenerIncluidaInactiva(
            usuarioId,
            categoriaId
        ) ?: throw IllegalArgumentException(
            "No se encontró la categoría"
        )
    }

    private suspend fun validarNombreDisponible(
        usuarioId: Long,
        tipo: TipoMovimiento,
        nombre: String,
        excluirCategoriaId: Long? = null
    ) {

        val nombreNormalizado =
            CategoriaBorrador.normalizarNombre(nombre)

        val categorias = categoriaDao.obtenerTodasPorTipo(
            usuarioId,
            tipo
        )

        val duplicada = categorias.firstOrNull {

            it.categoriaId != excluirCategoriaId &&

                    CategoriaBorrador.normalizarNombre(
                        it.nombre
                    ) == nombreNormalizado
        }

        if (duplicada != null) {

            if (duplicada.activo) {

                throw IllegalArgumentException(
                    "Ya existe una categoría con ese nombre"
                )

            } else {

                throw IllegalArgumentException(
                    "Ya existe una categoría desactivada " +
                            "con ese nombre. Puedes reactivarla."
                )
            }
        }
    }

    // ==========================================
    // CATEGORIAS PREDETERMINADAS
    // ==========================================

    internal suspend fun crearCategoriasIniciales(
        usuarioId: Long
    ) {

        val ingresos = listOf(

            "Sueldo" to "#16A34A",
            "Trabajos adicionales" to "#059669",
            "Regalos" to "#8B5CF6",
            "Inversiones" to "#0D9488",
            "Otros ingresos" to "#64748B"
        )

        val gastos = listOf(

            "Alimentación" to "#F97316",
            "Transporte" to "#3B82F6",
            "Educación" to "#6366F1",
            "Compras" to "#EC4899",
            "Hogar" to "#A855F7",
            "Salud" to "#EF4444",
            "Entretenimiento" to "#EAB308",
            "Servicios" to "#06B6D4",
            "Suscripciones" to "#14B8A6",
            "Otros gastos" to "#64748B"
        )

        val categoriasIngreso = ingresos.map {
                (nombre, color) ->

            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = nombre,
                tipo = TipoMovimiento.INGRESO,
                color = color
            )
        }

        val categoriasGasto = gastos.map {
                (nombre, color) ->

            CategoriaEntity(
                usuarioId = usuarioId,
                nombre = nombre,
                tipo = TipoMovimiento.GASTO,
                color = color
            )
        }

        categoriaDao.insertarTodas(
            categoriasIngreso + categoriasGasto
        )
    }
}