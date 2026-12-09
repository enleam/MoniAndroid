package com.enleam.moni.domain.models

data class SaldoAhorro(

    val saldoAcumuladoCentimos: Long = 0L,

    val reservadoCentimos: Long = 0L

) {

    init {

        require(reservadoCentimos >= 0L) {
            "El dinero reservado no puede ser negativo"
        }
    }

    // Saldo real disponible despues de reservar ahorros
    val saldoDisponibleCentimos: Long
        get() = Math.subtractExact(
            saldoAcumuladoCentimos,
            reservadoCentimos
        )

    // Monto que puede destinarse a nuevas metas
    val disponibleParaAhorrarCentimos: Long
        get() = maxOf(
            saldoDisponibleCentimos,
            0L
        )

    // Determinar si existe un deficit
    val tieneDeficit: Boolean
        get() = saldoDisponibleCentimos < 0L

    // Porcentaje del saldo reservado
    val porcentajeReservado: Double
        get() = if (saldoAcumuladoCentimos > 0L) {

            reservadoCentimos.toDouble() /
                    saldoAcumuladoCentimos.toDouble() *
                    100.0

        } else {

            0.0
        }

    companion object {

        // Construir el saldo a partir de las reservas
        fun desdeReservas(
            saldoAcumuladoCentimos: Long,
            reservasCentimos: List<Long>
        ): SaldoAhorro {

            val reservado = reservasCentimos.fold(
                0L
            ) { total, reserva ->

                require(reserva >= 0L) {
                    "La reserva no puede ser negativa"
                }

                Math.addExact(
                    total,
                    reserva
                )
            }

            return SaldoAhorro(
                saldoAcumuladoCentimos =
                    saldoAcumuladoCentimos,

                reservadoCentimos = reservado
            )
        }
    }
}