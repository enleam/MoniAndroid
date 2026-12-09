package com.enleam.moni.domain.models

data class MetaAhorroResumen(

    val metas: List<MetaAhorroDetalle> =
        emptyList(),

    val saldoAcumuladoCentimos: Long = 0L

) {

    // Metas que todavia no alcanzan su objetivo
    val metasActivas: List<MetaAhorroDetalle>
        get() = metas.filter {
            it.estaEnProgreso
        }

    // Metas que alcanzaron su objetivo
    val metasCompletadas: List<MetaAhorroDetalle>
        get() = metas.filter {
            it.estaCompletada
        }

    // Metas canceladas
    val metasCanceladas: List<MetaAhorroDetalle>
        get() = metas.filter {
            it.estaCancelada
        }

    val cantidadActivas: Int
        get() = metasActivas.size

    val cantidadCompletadas: Int
        get() = metasCompletadas.size

    val cantidadCanceladas: Int
        get() = metasCanceladas.size

    // Calcular el saldo y las reservas vigentes
    val saldo: SaldoAhorro
        get() = SaldoAhorro.desdeReservas(

            saldoAcumuladoCentimos =
                saldoAcumuladoCentimos,

            reservasCentimos = metas.map {
                it.reservadoCentimos
            }
        )

    // Objetivos de todas las metas no canceladas
    val totalObjetivoCentimos: Long
        get() = metas
            .filter { !it.estaCancelada }
            .fold(0L) { total, detalle ->

                Math.addExact(
                    total,
                    detalle.meta.montoObjetivoCentimos
                )
            }

    // Dinero pendiente para completar las metas
    val totalPendienteCentimos: Long
        get() = metasActivas.fold(0L) { total, detalle ->

            Math.addExact(
                total,
                detalle.progreso.faltanteCentimos
            )
        }
}