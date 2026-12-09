package com.enleam.moni.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.EstadoPresupuesto
import com.enleam.moni.domain.models.PresupuestoDetalle
import com.enleam.moni.domain.models.PresupuestoProgreso
import com.enleam.moni.domain.models.PresupuestoResumen
import com.enleam.moni.ui.theme.DarkWarning
import com.enleam.moni.ui.theme.LightWarning
import com.enleam.moni.util.CategoriaColorUtils
import com.enleam.moni.util.MonedaUtils
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// Formatear mes y anio
fun formatearPeriodoPresupuesto(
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

// Obtener color segun consumo
@Composable
private fun colorEstadoPresupuesto(
    estado: EstadoPresupuesto
): Color {

    return when (estado) {

        EstadoPresupuesto.NORMAL ->
            MaterialTheme.colorScheme.tertiary

        EstadoPresupuesto.ADVERTENCIA ->
            if (isSystemInDarkTheme()) {
                DarkWarning
            } else {
                LightWarning
            }

        EstadoPresupuesto.AGOTADO,
        EstadoPresupuesto.EXCEDIDO ->
            MaterialTheme.colorScheme.error
    }
}

// Formatear porcentaje
private fun formatearPorcentaje(
    porcentaje: Double
): String {

    return String.format(
        Locale.US,
        "%.1f%%",
        porcentaje
    )
}

// ==========================================
// SELECTOR DE PERIODO
// ==========================================

@Composable
fun SelectorPeriodoPresupuesto(
    periodo: YearMonth,
    esMesActual: Boolean,
    habilitado: Boolean = true,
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
                    enabled = habilitado &&
                            periodo > YearMonth.of(1900, 1)
                ) {

                    Text("‹")
                }

                Text(
                    text = formatearPeriodoPresupuesto(
                        periodo
                    ),

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography
                        .titleMedium,

                    textAlign = androidx.compose.ui.text.style
                        .TextAlign.Center,

                    fontWeight = FontWeight.SemiBold
                )

                TextButton(
                    onClick = onSiguiente,
                    enabled = habilitado &&
                            periodo < YearMonth.of(9999, 12)
                ) {

                    Text("›")
                }
            }

            if (!esMesActual) {

                TextButton(
                    onClick = onMesActual,
                    enabled = habilitado
                ) {

                    Text("Ir al mes actual")
                }
            }
        }
    }
}

// ==========================================
// RESUMEN GENERAL
// ==========================================

@Composable
fun TarjetaResumenPresupuestos(
    resumen: PresupuestoResumen
) {

    val excedido = resumen.balanceCentimos < 0L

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
                text = "Presupuesto total",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = MonedaUtils.formatear(
                    resumen.totalPresupuestadoCentimos
                ),

                style = MaterialTheme.typography.displaySmall,

                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Consumido",
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = MonedaUtils.formatear(
                        resumen.totalGastadoCentimos
                    ),

                    fontWeight = FontWeight.SemiBold
                )
            }

            LinearProgressIndicator(
                progress = {
                    resumen.progresoVisual
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),

                color = MaterialTheme.colorScheme
                    .onPrimaryContainer,

                trackColor = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.15f)
            )

            Text(
                text = if (excedido) {

                    "Excedido: " + MonedaUtils.formatear(
                        resumen.excedidoCentimos
                    )

                } else {

                    "Disponible: " + MonedaUtils.formatear(
                        resumen.disponibleCentimos
                    )
                },

                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${formatearPorcentaje(
                    resumen.porcentajeConsumido
                )} consumido",

                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            Text(
                text = "${resumen.cantidadPresupuestos} presupuestos",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "${resumen.cantidadEnAdvertencia} por agotarse · " +
                        "${resumen.cantidadAgotados} agotados · " +
                        "${resumen.cantidadExcedidos} excedidos",

                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// ==========================================
// PROGRESO DE UN PRESUPUESTO
// ==========================================

@Composable
fun IndicadorProgresoPresupuesto(
    progreso: PresupuestoProgreso
) {

    val color = colorEstadoPresupuesto(
        progreso.estado
    )

    Column(
        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = MonedaUtils.formatear(
                    progreso.gastadoCentimos
                ),

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                modifier = Modifier.weight(1f)
            )

            Text(
                text = formatearPorcentaje(
                    progreso.porcentajeConsumido
                ),

                color = color,

                fontWeight = FontWeight.SemiBold
            )
        }

        Text(
            text = "de " + MonedaUtils.formatear(
                progreso.limiteCentimos
            ),

            style = MaterialTheme.typography.bodyMedium,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LinearProgressIndicator(
            progress = {
                progreso.progresoVisual
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),

            color = color,

            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Text(
            text = if (progreso.excedidoCentimos > 0L) {

                "Excedido por " + MonedaUtils.formatear(
                    progreso.excedidoCentimos
                )

            } else {

                "Disponible: " + MonedaUtils.formatear(
                    progreso.disponibleCentimos
                )
            },

            color = color,

            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = progreso.estado.etiqueta,

            color = color,

            style = MaterialTheme.typography.labelMedium,

            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// TARJETA INDIVIDUAL
// ==========================================

@Composable
fun PresupuestoItem(
    detalle: PresupuestoDetalle,
    habilitado: Boolean = true,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {

    val colorCategoria = CategoriaColorUtils.obtenerColor(
        detalle.colorCategoria
    )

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

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(
                            colorCategoria,
                            CircleShape
                        )
                )

                Text(
                    text = detalle.nombreCategoria,

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.Bold,

                    modifier = Modifier.weight(1f)
                )
            }

            if (!detalle.categoriaActiva) {

                Text(
                    text = "Categoría desactivada",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }

            IndicadorProgresoPresupuesto(
                progreso = detalle.progreso
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.End
            ) {

                TextButton(
                    onClick = onEditar,
                    enabled = habilitado
                ) {

                    Text("Editar")
                }

                TextButton(
                    onClick = onEliminar,
                    enabled = habilitado,

                    colors = ButtonDefaults.textButtonColors(
                        contentColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {

                    Text("Eliminar")
                }
            }
        }
    }
}