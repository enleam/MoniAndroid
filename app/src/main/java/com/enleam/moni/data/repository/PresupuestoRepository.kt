package com.enleam.moni.data.repository

import androidx.room.withTransaction
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.PresupuestoEntity
import com.enleam.moni.domain.models.PresupuestoBorrador
import com.enleam.moni.domain.models.PresupuestoDetalle
import com.enleam.moni.domain.models.PresupuestoResumen
import com.enleam.moni.domain.models.TipoMovimiento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class PresupuestoRepository(
    private val database: MoniDatabase
) {

    private val presupuestoDao =
        database.presupuestoDao()

    private val categoriaDao =
        database.categoriaDao()

    private val usuarioDao =
        database.usuarioDao()

    private val movimientoRepository =
        MovimientoRepository(database)

    // ==========================================
    // CONSULTAR PRESUPUESTOS
    // ==========================================

    fun observarPresupuestos(
        usuarioId: Long,
        anio: Int,
        mes: Int,
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<PresupuestoResumen> {

        val presupuestos =
            presupuestoDao.obtenerPorMes(
                usuarioId = usuarioId,
                anio = anio,
                mes = mes
            )

        // Incluir categorias activas e inactivas
        val categorias =
            categoriaDao.observarTodas(usuarioId)

        val gastos =
            movimientoRepository.observarGastosPresupuesto(
                usuarioId = usuarioId,
                anio = anio,
                mes = mes,
                fechaActual = fechaActual
            )

        return combine(
            presupuestos,
            categorias,
            gastos
        ) { listaPresupuestos, listaCategorias, gastosPorCategoria ->

            val categoriasPorId =
                listaCategorias.associateBy {
                    it.categoriaId
                }

            val detalles = listaPresupuestos.map { presupuesto ->

                val categoria = checkNotNull(
                    categoriasPorId[presupuesto.categoriaId]
                ) {
                    "No se encontró la categoría del presupuesto"
                }

                PresupuestoDetalle(

                    presupuesto = presupuesto,

                    nombreCategoria = categoria.nombre,

                    colorCategoria = categoria.color,

                    categoriaActiva = categoria.activo,

                    gastadoCentimos = gastosPorCategoria[
                        presupuesto.categoriaId
                    ] ?: 0L
                )
            }

            PresupuestoResumen(
                presupuestos = detalles
            )
        }
    }

    // Obtener un presupuesto especifico
    suspend fun obtenerPresupuesto(
        usuarioId: Long,
        presupuestoId: Long
    ): PresupuestoEntity? {

        return presupuestoDao.obtenerPorId(
            usuarioId = usuarioId,
            presupuestoId = presupuestoId
        )?.takeIf {
            it.activo
        }
    }

    // Obtener categorias de gasto disponibles
    fun observarCategoriasGasto(
        usuarioId: Long
    ) = categoriaDao.obtenerPorTipo(
        usuarioId = usuarioId,
        tipo = TipoMovimiento.GASTO
    )

    // ==========================================
    // REGISTRAR PRESUPUESTO
    // ==========================================

    suspend fun registrar(
        usuarioId: Long,
        borrador: PresupuestoBorrador
    ): Long {

        borrador.validar()

        return database.withTransaction {

            validarUsuario(usuarioId)

            validarCategoria(
                usuarioId = usuarioId,
                categoriaId = borrador.categoriaId
            )

            val presupuestoExistente =
                presupuestoDao.obtenerPorCategoriaYMes(

                    usuarioId = usuarioId,

                    categoriaId = borrador.categoriaId,

                    anio = borrador.anio,

                    mes = borrador.mes
                )

            when {

                // Crear un presupuesto nuevo
                presupuestoExistente == null -> {

                    presupuestoDao.insertar(

                        PresupuestoEntity(

                            usuarioId = usuarioId,

                            categoriaId = borrador.categoriaId,

                            anio = borrador.anio,

                            mes = borrador.mes,

                            montoPresupuestadoCentimos =
                                borrador.limiteCentimos
                        )
                    )
                }

                // Rechazar presupuestos duplicados
                presupuestoExistente.activo -> {

                    throw IllegalArgumentException(
                        "Ya existe un presupuesto para esta " +
                                "categoría en el mes seleccionado"
                    )
                }

                // Reactivar un presupuesto eliminado
                else -> {

                    val filasActualizadas =
                        presupuestoDao.actualizar(

                            usuarioId = usuarioId,

                            presupuestoId =
                                presupuestoExistente.presupuestoId,

                            montoCentimos =
                                borrador.limiteCentimos
                        )

                    check(filasActualizadas == 1) {
                        "No se pudo reactivar el presupuesto"
                    }

                    presupuestoExistente.presupuestoId
                }
            }
        }
    }

    // ==========================================
    // ACTUALIZAR PRESUPUESTO
    // ==========================================

    suspend fun actualizar(
        usuarioId: Long,
        presupuestoId: Long,
        limiteCentimos: Long
    ) {

        require(limiteCentimos > 0L) {
            "El presupuesto debe ser mayor a cero"
        }

        database.withTransaction {

            validarUsuario(usuarioId)

            obtenerPresupuestoActivo(
                usuarioId,
                presupuestoId
            )

            val filasActualizadas =
                presupuestoDao.actualizar(

                    usuarioId = usuarioId,

                    presupuestoId = presupuestoId,

                    montoCentimos = limiteCentimos
                )

            check(filasActualizadas == 1) {
                "No se pudo actualizar el presupuesto"
            }
        }
    }

    // ==========================================
    // ELIMINAR PRESUPUESTO
    // ==========================================

    suspend fun eliminar(
        usuarioId: Long,
        presupuestoId: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            obtenerPresupuestoActivo(
                usuarioId,
                presupuestoId
            )

            val filasActualizadas =
                presupuestoDao.eliminar(

                    usuarioId = usuarioId,

                    presupuestoId = presupuestoId
                )

            check(filasActualizadas == 1) {
                "No se pudo eliminar el presupuesto"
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
            usuarioDao.obtenerPorId(usuarioId)?.activo == true
        ) {
            "El usuario no está disponible"
        }
    }

    private suspend fun validarCategoria(
        usuarioId: Long,
        categoriaId: Long
    ) {

        val categoria =
            categoriaDao.obtenerIncluidaInactiva(

                usuarioId = usuarioId,

                categoriaId = categoriaId

            ) ?: throw IllegalArgumentException(
                "La categoría seleccionada no es válida"
            )

        require(categoria.activo) {
            "La categoría se encuentra desactivada"
        }

        require(
            categoria.tipo == TipoMovimiento.GASTO
        ) {
            "Solo puedes asignar presupuestos a categorías de gasto"
        }
    }

    private suspend fun obtenerPresupuestoActivo(
        usuarioId: Long,
        presupuestoId: Long
    ): PresupuestoEntity {

        return obtenerPresupuesto(

            usuarioId = usuarioId,

            presupuestoId = presupuestoId

        ) ?: throw IllegalArgumentException(
            "No se encontró el presupuesto o ya fue eliminado"
        )
    }
}