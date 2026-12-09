package com.enleam.moni.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.ReporteFinanciero
import com.enleam.moni.domain.models.ReporteMensual
import com.enleam.moni.domain.models.ResumenMensual
import com.enleam.moni.util.MonedaUtils
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// ==========================================
// FORMATOS
// ==========================================

fun formatearPeriodoReporte(
    periodo: YearMonth
): String {

    val locale = Locale.forLanguageTag("es-PE")

    return periodo.format(

        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            locale
        )

    ).replaceFirstChar {
        it.titlecase(locale)
    }
}

fun formatearPorcentajeReporte(
    porcentaje: Double?
): String {

    return porcentaje?.let {

        String.format(
            Locale.US,
            "%.1f%%",
            it
        )

    } ?: "N/D"
}

// ==========================================
// CONTENEDOR DE REPORTES
// ==========================================

@Composable
fun ReporteTarjeta(

    titulo: String,

    subtitulo: String? = null,

    contenido: @Composable ColumnScope.() -> Unit

) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.large,

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = titulo,

                style = MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold
            )

            subtitulo?.let {

                Text(
                    text = it,

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }

            contenido()
        }
    }
}

// ==========================================
// SELECTOR DEL PERIODO
// ==========================================

@Composable
fun SelectorPeriodoReporte(

    periodo: YearMonth,

    esMesActual: Boolean,

    puedeAvanzar: Boolean,

    puedeRetroceder: Boolean,

    onAnterior: () -> Unit,

    onSiguiente: () -> Unit,

    onMesActual: () -> Unit

) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(

            modifier = Modifier.padding(8.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onAnterior,
                    enabled = puedeRetroceder
                ) {

                    Text("‹")
                }

                Text(
                    text = formatearPeriodoReporte(
                        periodo
                    ),

                    modifier = Modifier.weight(1f),

                    textAlign = androidx.compose.ui.text.style
                        .TextAlign.Center,

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.SemiBold
                )

                TextButton(
                    onClick = onSiguiente,
                    enabled = puedeAvanzar
                ) {

                    Text("›")
                }
            }

            if (!esMesActual) {

                TextButton(
                    onClick = onMesActual
                ) {

                    Text("Ir al mes actual")
                }
            }
        }
    }
}

// ==========================================
// RESUMEN FINANCIERO
// ==========================================

@Composable
fun TarjetaBalanceReporte(

    reporte: ReporteMensual

) {

    val tasa = reporte.tasaAhorro

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.extraLarge,

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.primaryContainer,

            contentColor =
                MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Balance mensual",

                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = MonedaUtils.formatear(
                    reporte.balanceCentimos
                ),

                style = MaterialTheme.typography.displaySmall,

                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(

                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Tasa de ahorro",

                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = formatearPorcentajeReporte(tasa),

                    fontWeight = FontWeight.SemiBold
                )
            }

            if (tasa != null) {

                LinearProgressIndicator(

                    progress = {
                        (tasa / 100.0)
                            .coerceIn(0.0, 1.0)
                            .toFloat()
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),

                    color = MaterialTheme.colorScheme
                        .onPrimaryContainer,

                    trackColor = MaterialTheme.colorScheme
                        .onPrimaryContainer.copy(alpha = 0.15f)
                )
            }

            Text(
                text = "Ingresos del periodo que no fueron gastados.",

                style = MaterialTheme.typography.bodySmall
            )

            if (reporte.balanceCentimos < 0L) {

                Text(
                    text = "Tus gastos superaron tus ingresos.",

                    fontWeight = FontWeight.SemiBold,

                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Text(

                text = if (reporte.cantidadMovimientos == 1) {

                    "1 movimiento registrado"

                } else {

                    "${reporte.cantidadMovimientos} movimientos registrados"
                },

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ==========================================
// TARJETAS DE INGRESOS Y GASTOS
// ==========================================

@Composable
fun TarjetasTotalesReporte(
    reporte: ReporteMensual
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        TarjetaImporteReporte(

            titulo = "Ingresos",

            monto = reporte.ingresosCentimos,

            cantidad = reporte.cantidadIngresos,

            esIngreso = true,

            modifier = Modifier.weight(1f)
        )

        TarjetaImporteReporte(

            titulo = "Gastos",

            monto = reporte.gastosCentimos,

            cantidad = reporte.cantidadGastos,

            esIngreso = false,

            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaImporteReporte(

    titulo: String,

    monto: Long,

    cantidad: Int,

    esIngreso: Boolean,

    modifier: Modifier = Modifier

) {

    val color = if (esIngreso) {

        MaterialTheme.colorScheme.tertiary

    } else {

        MaterialTheme.colorScheme.error
    }

    Card(

        modifier = modifier,

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = if (esIngreso) "↙" else "↗",

                color = color,

                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = titulo,

                style = MaterialTheme.typography.bodyMedium,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = MonedaUtils.formatear(monto),

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                color = color
            )

            Text(
                text = if (cantidad == 1) {
                    "1 movimiento"
                } else {
                    "$cantidad movimientos"
                },

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ==========================================
// INDICADORES DEL MES
// ==========================================

@Composable
fun IndicadoresReporte(
    reporte: ReporteMensual
) {

    ReporteTarjeta(
        titulo = "Indicadores del mes"
    ) {

        FilaIndicadorReporte(

            etiqueta = "Gasto diario promedio",

            valor = MonedaUtils.formatear(
                reporte.gastoDiarioPromedioCentimos
            )
        )

        Text(
            text = "Calculado sobre ${reporte.diasTranscurridos} días.",

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        FilaIndicadorReporte(

            etiqueta = "Categoría con mayor gasto",

            valor = reporte.categoriaMayorGasto
                ?.nombreCategoria ?: "Sin gastos"
        )

        reporte.categoriaMayorGasto?.let {

            Text(
                text = MonedaUtils.formatear(
                    it.montoCentimos
                ) + " · " +
                        formatearPorcentajeReporte(
                            it.porcentaje
                        ) + " del gasto total",

                color = MaterialTheme.colorScheme.error,

                style = MaterialTheme.typography.bodySmall
            )
        }

        HorizontalDivider()

        FilaIndicadorReporte(

            etiqueta = "Principal fuente de ingresos",

            valor = reporte.categoriaMayorIngreso
                ?.nombreCategoria ?: "Sin ingresos"
        )

        reporte.categoriaMayorIngreso?.let {

            Text(
                text = MonedaUtils.formatear(
                    it.montoCentimos
                ) + " · " +
                        formatearPorcentajeReporte(
                            it.porcentaje
                        ) + " del ingreso total",

                color = MaterialTheme.colorScheme.tertiary,

                style = MaterialTheme.typography.bodySmall
            )
        }

        HorizontalDivider()

        FilaIndicadorReporte(

            etiqueta = "Ingresos destinados a gastos",

            valor = formatearPorcentajeReporte(
                reporte.porcentajeGastos
            )
        )
    }
}

@Composable
private fun FilaIndicadorReporte(

    etiqueta: String,

    valor: String

) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = etiqueta,

            style = MaterialTheme.typography.bodyMedium,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = valor,

            style = MaterialTheme.typography.titleMedium,

            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// COMPARACION MENSUAL
// ==========================================

@Composable
fun TarjetaComparacionMensual(

    reporte: ReporteFinanciero,

    esPeriodoParcial: Boolean

) {

    ReporteTarjeta(

        titulo = "Comparación mensual",

        subtitulo = formatearPeriodoReporte(
            reporte.mensual.periodo
        ) + " vs. " + formatearPeriodoReporte(
            reporte.mesAnterior.periodo
        )
    ) {

        ComparacionIndicador(

            titulo = "Ingresos",

            actual = reporte.mensual.ingresosCentimos,

            anterior = reporte.mesAnterior.ingresosCentimos,

            diferencia = reporte.diferenciaIngresosCentimos,

            variacion = reporte.variacionIngresos,

            aumentoPositivo = true
        )

        HorizontalDivider()

        ComparacionIndicador(

            titulo = "Gastos",

            actual = reporte.mensual.gastosCentimos,

            anterior = reporte.mesAnterior.gastosCentimos,

            diferencia = reporte.diferenciaGastosCentimos,

            variacion = reporte.variacionGastos,

            aumentoPositivo = false
        )

        HorizontalDivider()

        ComparacionIndicador(

            titulo = "Balance",

            actual = reporte.mensual.balanceCentimos,

            anterior = reporte.mesAnterior.balanceCentimos,

            diferencia = reporte.diferenciaBalanceCentimos,

            variacion = null,

            aumentoPositivo = true,

            mostrarPorcentaje = false
        )

        if (esPeriodoParcial) {

            Text(
                text = "El mes actual aún no ha terminado. " +
                        "La comparación se realiza con el mes anterior completo.",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ComparacionIndicador(

    titulo: String,

    actual: Long,

    anterior: Long,

    diferencia: Long,

    variacion: Double?,

    aumentoPositivo: Boolean,

    mostrarPorcentaje: Boolean = true

) {

    val favorable = if (aumentoPositivo) {

        diferencia > 0L

    } else {

        diferencia < 0L
    }

    val color = when {

        diferencia == 0L ->
            MaterialTheme.colorScheme.onSurfaceVariant

        favorable ->
            MaterialTheme.colorScheme.tertiary

        else ->
            MaterialTheme.colorScheme.error
    }

    Column(

        verticalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = titulo,

            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "Actual: " +
                    MonedaUtils.formatear(actual)
        )

        Text(
            text = "Anterior: " +
                    MonedaUtils.formatear(anterior),

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = "Diferencia: " +
                    (if (diferencia > 0L) "+" else "") +
                    MonedaUtils.formatear(diferencia),

            color = color,

            fontWeight = FontWeight.SemiBold
        )

        if (mostrarPorcentaje) {

            Text(
                text = if (variacion == null) {

                    "Variación porcentual: N/D"

                } else {

                    "Variación: " +
                            (if (variacion > 0.0) "+" else "") +
                            formatearPorcentajeReporte(variacion)
                },

                color = color,

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}