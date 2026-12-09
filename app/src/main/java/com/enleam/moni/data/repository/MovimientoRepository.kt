package com.enleam.moni.data.repository

import androidx.room.withTransaction
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.DashboardDatos
import com.enleam.moni.domain.models.MovimientoBorrador
import com.enleam.moni.domain.models.MovimientoConCategoria
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.FechaUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

import com.enleam.moni.domain.models.PresupuestoCalculadora
import kotlinx.coroutines.flow.map
import java.time.YearMonth

class MovimientoRepository(
    private val database: MoniDatabase
) {

    private val movimientoDao = database.movimientoDao()

    private val categoriaDao = database.categoriaDao()

    private val usuarioDao = database.usuarioDao()

    // ==========================================
    // DASHBOARD
    // ==========================================

    fun observarDashboard(
        usuarioId: Long,
        fechaActual: LocalDate
    ): Flow<DashboardDatos> {

        val inicioMes = FechaUtils.inicioMes(
            fechaActual.year,
            fechaActual.monthValue
        )

        val inicioMesSiguiente =
            FechaUtils.inicioMesSiguiente(
                fechaActual.year,
                fechaActual.monthValue
            )

        val finHoy = fechaActual.plusDays(1)

        val finPeriodo = minOf(
            inicioMesSiguiente,
            finHoy
        )

        val resumenMensual =
            movimientoDao.obtenerResumenMensual(
                usuarioId = usuarioId,
                fechaInicio = inicioMes,
                fechaFin = finPeriodo
            )

        val saldoAcumulado =
            movimientoDao.obtenerSaldoAcumulado(
                usuarioId = usuarioId,
                fechaFin = finHoy
            )

        val movimientosRecientes =
            movimientoDao.obtenerMovimientosRecientes(
                usuarioId = usuarioId,
                fechaInicio = inicioMes,
                fechaFin = finPeriodo
            )

        return combine(
            resumenMensual,
            saldoAcumulado,
            movimientosRecientes
        ) { resumen, saldo, movimientos ->

            DashboardDatos(
                saldoAcumuladoCentimos = saldo,
                resumenMensual = resumen,
                movimientosRecientes = movimientos
            )
        }
    }

    // ==========================================
    // CONSULTAS DE MOVIMIENTOS
    // ==========================================

    // Obtener exclusivamente movimientos del mes actual
    fun observarMovimientosMes(
        usuarioId: Long,
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<List<MovimientoConCategoria>> {

        val inicioMes = FechaUtils.inicioMes(
            fechaActual.year,
            fechaActual.monthValue
        )

        val finMes = FechaUtils.inicioMesSiguiente(
            fechaActual.year,
            fechaActual.monthValue
        )

        val finPeriodo = minOf(
            finMes,
            fechaActual.plusDays(1)
        )

        return movimientoDao.obtenerMovimientosConCategoria(
            usuarioId = usuarioId,
            fechaInicio = inicioMes,
            fechaFin = finPeriodo
        )
    }

    // Obtener movimientos de un mes y año especificos
    fun observarMovimientosPorMes(
        usuarioId: Long,
        anio: Int,
        mes: Int
    ): Flow<List<MovimientoConCategoria>> {

        val inicio = FechaUtils.inicioMes(
            anio,
            mes
        )

        val fin = FechaUtils.inicioMesSiguiente(
            anio,
            mes
        )

        return movimientoDao.obtenerMovimientosConCategoria(
            usuarioId = usuarioId,
            fechaInicio = inicio,
            fechaFin = fin
        )
    }

    // Obtener un movimiento especifico
    suspend fun obtenerMovimiento(
        usuarioId: Long,
        movimientoId: Long
    ): MovimientoEntity? {

        return movimientoDao.obtenerPorId(
            usuarioId = usuarioId,
            movimientoId = movimientoId
        )
    }

    // Obtener categorias activas por tipo
    fun observarCategorias(
        usuarioId: Long,
        tipo: TipoMovimiento
    ): Flow<List<CategoriaEntity>> {

        return categoriaDao.obtenerPorTipo(
            usuarioId = usuarioId,
            tipo = tipo
        )
    }

    // ==========================================
    // REGISTRAR MOVIMIENTO
    // ==========================================

    suspend fun registrar(
        usuarioId: Long,
        borrador: MovimientoBorrador
    ): Long {

        borrador.validar()

        return database.withTransaction {

            validarUsuario(usuarioId)

            validarCategoria(
                usuarioId = usuarioId,
                categoriaId = borrador.categoriaId,
                tipo = borrador.tipo
            )

            val movimiento = MovimientoEntity(

                usuarioId = usuarioId,

                categoriaId = borrador.categoriaId,

                tipo = borrador.tipo,

                montoCentimos = borrador.montoCentimos,

                fecha = borrador.fecha,

                descripcion = limpiarTexto(
                    borrador.descripcion
                ),

                metodoPago = limpiarTexto(
                    borrador.metodoPago
                )
            )

            movimientoDao.insertar(movimiento)
        }
    }

    // ==========================================
    // EDITAR MOVIMIENTO
    // ==========================================

    suspend fun actualizar(
        usuarioId: Long,
        movimientoId: Long,
        borrador: MovimientoBorrador
    ) {

        borrador.validar()

        database.withTransaction {

            validarUsuario(usuarioId)

            val movimientoActual =
                movimientoDao.obtenerPorId(
                    usuarioId = usuarioId,
                    movimientoId = movimientoId
                ) ?: throw IllegalArgumentException(
                    "No se encontró el movimiento"
                )

            // Permitir conservar una categoria desactivada
            // si el movimiento ya estaba asociado a ella
            val conservaCategoria =
                movimientoActual.categoriaId ==
                        borrador.categoriaId &&
                        movimientoActual.tipo == borrador.tipo

            validarCategoria(
                usuarioId = usuarioId,
                categoriaId = borrador.categoriaId,
                tipo = borrador.tipo,
                permitirInactiva = conservaCategoria
            )

            val filasActualizadas =
                movimientoDao.actualizar(

                    usuarioId = usuarioId,

                    movimientoId = movimientoId,

                    categoriaId = borrador.categoriaId,

                    tipo = borrador.tipo,

                    montoCentimos = borrador.montoCentimos,

                    fecha = borrador.fecha,

                    descripcion = limpiarTexto(
                        borrador.descripcion
                    ),

                    metodoPago = limpiarTexto(
                        borrador.metodoPago
                    )
                )

            check(filasActualizadas == 1) {
                "No se pudo actualizar el movimiento"
            }
        }
    }

    // ==========================================
    // ELIMINAR MOVIMIENTO
    // ==========================================

    suspend fun eliminar(
        usuarioId: Long,
        movimientoId: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val filasActualizadas =
                movimientoDao.eliminar(
                    usuarioId = usuarioId,
                    movimientoId = movimientoId
                )

            require(filasActualizadas == 1) {
                "No se encontró el movimiento o ya fue eliminado"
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

    private suspend fun validarCategoria(
        usuarioId: Long,
        categoriaId: Long,
        tipo: TipoMovimiento,
        permitirInactiva: Boolean = false
    ) {

        val categoria = categoriaDao.obtenerPorId(
            usuarioId = usuarioId,
            categoriaId = categoriaId
        ) ?: throw IllegalArgumentException(
            "La categoría seleccionada no es válida"
        )

        require(
            categoria.activo || permitirInactiva
        ) {
            "La categoría se encuentra desactivada"
        }

        require(categoria.tipo == tipo) {
            "La categoría no corresponde al tipo de movimiento"
        }
    }

    private fun limpiarTexto(
        texto: String?
    ): String? {

        return texto
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    // Obtener una categoria, incluso si esta desactivada
    suspend fun obtenerCategoria(
        usuarioId: Long,
        categoriaId: Long
    ): CategoriaEntity? {

        return categoriaDao.obtenerPorId(
            usuarioId = usuarioId,
            categoriaId = categoriaId
        )
    }

    // Obtener gastos acumulados por categoria y periodo
    fun observarGastosPresupuesto(
        usuarioId: Long,
        anio: Int,
        mes: Int,
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<Map<Long, Long>> {

        val periodo = YearMonth.of(
            anio,
            mes
        )

        return observarMovimientosPorMes(
            usuarioId = usuarioId,
            anio = anio,
            mes = mes
        ).map { movimientos ->

            PresupuestoCalculadora.gastosPorCategoria(
                movimientos = movimientos,
                periodo = periodo,
                fechaActual = fechaActual
            )
        }
    }
}