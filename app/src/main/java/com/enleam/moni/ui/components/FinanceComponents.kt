package com.enleam.moni.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.data.local.entities.MovimientoEntity
import com.enleam.moni.domain.models.ResumenMensual
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.MonedaUtils
import java.time.format.DateTimeFormatter
import java.util.Locale

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import com.enleam.moni.util.CategoriaColorUtils

// Tarjeta principal del saldo acumulado
@Composable
fun TarjetaSaldo(
    saldoCentimos: Long,
    periodo: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),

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
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Saldo disponible",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "PEN",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = MonedaUtils.formatear(saldoCentimos),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.15f)
            )

            Text(
                text = "Saldo acumulado",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = periodo,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// Tarjeta individual de ingresos o gastos
@Composable
fun TarjetaIndicador(
    titulo: String,
    montoCentimos: Long,
    tipo: TipoMovimiento,
    modifier: Modifier = Modifier
) {

    val esIngreso = tipo == TipoMovimiento.INGRESO

    val colorIndicador = if (esIngreso) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.error
    }

    Card(
        modifier = modifier,

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Surface(
                modifier = Modifier.size(36.dp),
                shape = MaterialTheme.shapes.medium,
                color = colorIndicador.copy(alpha = 0.12f)
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (esIngreso) "↙" else "↗",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorIndicador,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = MonedaUtils.formatear(montoCentimos),
                style = MaterialTheme.typography.titleLarge,
                color = colorIndicador,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Resumen de ingresos y gastos
@Composable
fun ResumenIngresosGastos(
    resumen: ResumenMensual
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        TarjetaIndicador(
            titulo = "Ingresos del mes",
            montoCentimos = resumen.ingresosCentimos,
            tipo = TipoMovimiento.INGRESO,
            modifier = Modifier.weight(1f)
        )

        TarjetaIndicador(
            titulo = "Gastos del mes",
            montoCentimos = resumen.gastosCentimos,
            tipo = TipoMovimiento.GASTO,
            modifier = Modifier.weight(1f)
        )
    }
}

// Tarjeta del balance mensual
@Composable
fun TarjetaBalanceMensual(
    resumen: ResumenMensual
) {

    val balance = resumen.balanceCentimos

    val colorBalance = when {

        balance > 0L -> MaterialTheme.colorScheme.tertiary

        balance < 0L -> MaterialTheme.colorScheme.error

        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Balance mensual",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = MonedaUtils.formatear(balance),
                    style = MaterialTheme.typography.titleMedium,
                    color = colorBalance,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider()

            Text(
                text = "${resumen.cantidadMovimientos} movimientos registrados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Componente para representar un movimiento financiero
@Composable
fun MovimientoItem(
    movimiento: MovimientoEntity,
    nombreCategoria: String,
    modifier: Modifier = Modifier,
    colorCategoria: String? = null,
    onClick: (() -> Unit)? = null
) {

    val esIngreso =
        movimiento.tipo == TipoMovimiento.INGRESO

    val colorMonto = if (esIngreso) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.error
    }

    val montoFormateado = if (esIngreso) {

        MonedaUtils.formatearIngreso(
            movimiento.montoCentimos
        )

    } else {

        MonedaUtils.formatearGasto(
            movimiento.montoCentimos
        )
    }

    val formatoFecha = DateTimeFormatter.ofPattern(
        "dd MMM yyyy",
        Locale.forLanguageTag("es-PE")
    )

    val fechaFormateada =
        movimiento.fecha.format(formatoFecha)

    val modificadorClick = if (onClick != null) {

        Modifier.clickable(onClick = onClick)

    } else {

        Modifier
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(modificadorClick),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        shape = MaterialTheme.shapes.medium
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                modifier = Modifier.size(42.dp),
                shape = MaterialTheme.shapes.medium,
                color = colorMonto.copy(alpha = 0.12f)
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (esIngreso) "↙" else "↗",
                        color = colorMonto,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    if (colorCategoria != null) {

                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    color = CategoriaColorUtils.obtenerColor(
                                        colorCategoria
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }

                    Text(
                        text = nombreCategoria,

                        style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.SemiBold
                    )
                }

                movimiento.descripcion
                    ?.takeIf { it.isNotBlank() }
                    ?.let { descripcion ->

                        Text(
                            text = descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }

                Text(
                    text = fechaFormateada,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                movimiento.metodoPago
                    ?.takeIf { it.isNotBlank() }
                    ?.let { metodo ->

                        Text(
                            text = metodo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
            }

            Text(
                text = montoFormateado,
                style = MaterialTheme.typography.titleSmall,
                color = colorMonto,
                fontWeight = FontWeight.Bold
            )
        }
    }
}