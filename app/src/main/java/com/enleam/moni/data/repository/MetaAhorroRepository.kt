package com.enleam.moni.data.repository

import androidx.room.withTransaction
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.local.entities.MetaAhorroEntity
import com.enleam.moni.domain.models.EstadoMeta
import com.enleam.moni.domain.models.MetaAhorroBorrador
import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.domain.models.MetaAhorroResumen
import com.enleam.moni.domain.models.SaldoAhorro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class MetaAhorroRepository(

    private val database: MoniDatabase

) {

    private val metaDao =
        database.metaAhorroDao()

    private val movimientoDao =
        database.movimientoDao()

    private val usuarioDao =
        database.usuarioDao()

    // ==========================================
    // CONSULTAR METAS Y SALDO
    // ==========================================

    fun observarResumen(
        usuarioId: Long,
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<MetaAhorroResumen> {

        val metas = metaDao.observarTodas(
            usuarioId
        )

        val saldoAcumulado =
            movimientoDao.obtenerSaldoAcumulado(

                usuarioId = usuarioId,

                fechaFin = fechaActual.plusDays(1)
            )

        return combine(
            metas,
            saldoAcumulado
        ) { listaMetas, saldo ->

            MetaAhorroResumen(

                metas = listaMetas.map {

                    MetaAhorroDetalle(meta = it)
                },

                saldoAcumuladoCentimos = saldo
            )
        }
    }

    // Obtener saldo para el dashboard
    fun observarSaldoAhorro(
        usuarioId: Long,
        fechaActual: LocalDate = LocalDate.now()
    ): Flow<SaldoAhorro> {

        return observarResumen(

            usuarioId = usuarioId,

            fechaActual = fechaActual

        ).map {

            it.saldo
        }
    }

    // Obtener una meta no cancelada
    suspend fun obtenerMeta(
        usuarioId: Long,
        metaId: Long
    ): MetaAhorroEntity? {

        return metaDao.obtenerPorId(
            usuarioId = usuarioId,
            metaId = metaId
        )
    }

    // ==========================================
    // CREAR META
    // ==========================================

    suspend fun registrar(
        usuarioId: Long,
        borrador: MetaAhorroBorrador
    ): Long {

        borrador.validarCreacion()

        return database.withTransaction {

            validarUsuario(usuarioId)

            metaDao.insertar(

                MetaAhorroEntity(

                    usuarioId = usuarioId,

                    nombre = borrador.nombreLimpio,

                    descripcion =
                        borrador.descripcionLimpia,

                    montoObjetivoCentimos =
                        borrador.objetivoCentimos,

                    montoActualCentimos = 0L,

                    fechaObjetivo =
                        borrador.fechaLimite,

                    estado = EstadoMeta.ACTIVA,

                    activo = true
                )
            )
        }
    }

    // ==========================================
    // EDITAR META
    // ==========================================

    suspend fun actualizar(
        usuarioId: Long,
        metaId: Long,
        borrador: MetaAhorroBorrador
    ) {

        borrador.validar()

        database.withTransaction {

            validarUsuario(usuarioId)

            val meta = obtenerMetaVigente(
                usuarioId,
                metaId
            )

            val progreso =
                MetaAhorroDetalle(meta).progreso

            progreso.validarNuevoObjetivo(
                borrador.objetivoCentimos
            )

            // Permitir conservar una fecha ya vencida,
            // pero no seleccionar una nueva fecha pasada
            if (
                borrador.fechaLimite !=
                meta.fechaObjetivo
            ) {

                require(
                    borrador.fechaLimite == null ||
                            !borrador.fechaLimite
                                .isBefore(LocalDate.now())
                ) {
                    "La nueva fecha límite no puede ser anterior a hoy"
                }
            }

            val filasActualizadas =
                metaDao.actualizar(

                    usuarioId = usuarioId,

                    metaId = metaId,

                    nombre = borrador.nombreLimpio,

                    descripcion =
                        borrador.descripcionLimpia,

                    montoObjetivoCentimos =
                        borrador.objetivoCentimos,

                    fechaObjetivo =
                        borrador.fechaLimite
                )

            check(filasActualizadas == 1) {
                "No se pudo actualizar la meta"
            }
        }
    }

    // ==========================================
    // AGREGAR AHORRO
    // ==========================================

    suspend fun agregarAhorro(
        usuarioId: Long,
        metaId: Long,
        montoCentimos: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val meta = obtenerMetaVigente(
                usuarioId,
                metaId
            )

            val progreso =
                MetaAhorroDetalle(meta).progreso

            // Obtener el saldo actualizado
            val saldo = obtenerSaldoActual(
                usuarioId
            )

            // Validar objetivo y saldo disponible
            progreso.validarAporte(

                montoCentimos = montoCentimos,

                saldoDisponibleCentimos =
                    saldo.saldoDisponibleCentimos
            )

            val filasActualizadas =
                metaDao.agregarAhorro(

                    usuarioId = usuarioId,

                    metaId = metaId,

                    montoCentimos = montoCentimos
                )

            check(filasActualizadas == 1) {
                "No se pudo agregar el ahorro"
            }
        }
    }

    // ==========================================
    // RETIRAR AHORRO
    // ==========================================

    suspend fun retirarAhorro(
        usuarioId: Long,
        metaId: Long,
        montoCentimos: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            val meta = obtenerMetaVigente(
                usuarioId,
                metaId
            )

            val progreso =
                MetaAhorroDetalle(meta).progreso

            progreso.validarRetiro(
                montoCentimos
            )

            val filasActualizadas =
                metaDao.retirarAhorro(

                    usuarioId = usuarioId,

                    metaId = metaId,

                    montoCentimos = montoCentimos
                )

            check(filasActualizadas == 1) {
                "No se pudo retirar el ahorro"
            }
        }
    }

    // ==========================================
    // CANCELAR META
    // ==========================================

    suspend fun cancelar(
        usuarioId: Long,
        metaId: Long
    ) {

        database.withTransaction {

            validarUsuario(usuarioId)

            obtenerMetaVigente(
                usuarioId,
                metaId
            )

            val filasActualizadas =
                metaDao.eliminar(

                    usuarioId = usuarioId,

                    metaId = metaId
                )

            check(filasActualizadas == 1) {
                "No se pudo cancelar la meta"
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
            usuarioDao.obtenerPorId(usuarioId)
                ?.activo == true
        ) {
            "El usuario no está disponible"
        }
    }

    private suspend fun obtenerMetaVigente(
        usuarioId: Long,
        metaId: Long
    ): MetaAhorroEntity {

        return metaDao.obtenerPorId(

            usuarioId = usuarioId,

            metaId = metaId

        ) ?: throw IllegalArgumentException(
            "No se encontró la meta o ya fue cancelada"
        )
    }

    // Consultar el saldo dentro de la transaccion
    private suspend fun obtenerSaldoActual(
        usuarioId: Long
    ): SaldoAhorro {

        val saldoAcumulado =
            movimientoDao.obtenerSaldoAcumulado(

                usuarioId = usuarioId,

                fechaFin = LocalDate.now().plusDays(1)

            ).first()

        val reservado =
            metaDao.obtenerTotalReservado(
                usuarioId
            )

        return SaldoAhorro(

            saldoAcumuladoCentimos =
                saldoAcumulado,

            reservadoCentimos =
                reservado
        )
    }

    // Obtener metas vigentes sin volver a consultar el saldo
    fun observarMetasVigentes(
        usuarioId: Long
    ): Flow<List<MetaAhorroDetalle>> {

        return metaDao.obtenerMetas(usuarioId)

            .map { metas ->

                metas.map {

                    MetaAhorroDetalle(meta = it)
                }
            }
    }
}