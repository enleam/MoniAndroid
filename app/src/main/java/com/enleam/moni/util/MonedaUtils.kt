package com.enleam.moni.util

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MonedaUtils {

    // Convertir centimos a soles
    fun centimosASoles(
        montoCentimos: Long
    ): BigDecimal {

        return BigDecimal.valueOf(
            montoCentimos,
            2
        )
    }

    // Convertir soles a centimos sin perder precision
    fun solesACentimos(
        montoSoles: BigDecimal
    ): Long {

        return montoSoles
            .movePointRight(2)
            .longValueExact()
    }

    // Formatear un monto en soles
    fun formatear(
        montoCentimos: Long
    ): String {

        val monto = centimosASoles(
            montoCentimos
        )

        val simbolos = DecimalFormatSymbols(
            Locale.US
        )

        val formato = DecimalFormat(
            "#,##0.00",
            simbolos
        )

        val montoFormateado = formato.format(
            monto.abs()
        )

        return if (montoCentimos < 0) {

            "-S/ $montoFormateado"

        } else {

            "S/ $montoFormateado"
        }
    }

    // Formato para los ingresos
    fun formatearIngreso(
        montoCentimos: Long
    ): String {

        require(montoCentimos >= 0L)

        return "+${formatear(montoCentimos)}"
    }

    // Formato para los gastos
    fun formatearGasto(
        montoCentimos: Long
    ): String {

        require(montoCentimos >= 0L)

        return formatear(-montoCentimos)
    }
}