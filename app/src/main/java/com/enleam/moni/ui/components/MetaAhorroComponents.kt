package com.enleam.moni.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.MetaAhorroDetalle
import com.enleam.moni.domain.models.MetaAhorroResumen
import com.enleam.moni.util.MonedaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ==========================================
// RESUMEN FINANCIERO
// ==========================================

@Composable
fun TarjetaResumenMetas(
    resumen: MetaAhorroResumen,
    esDashboard: Boolean = false,
    periodo: String? = null
) {

    val saldo = resumen.saldo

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
                text = if (esDashboard) {
                    "Saldo disponible"
                } else {
                    "Total reservado"
                },
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = MonedaUtils.formatear(
                    if (esDashboard) {
                        saldo.saldoDisponibleCentimos
                    } else {
                        saldo.reservadoCentimos
                    }
                ),

                style = MaterialTheme.typography.displaySmall,

                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            FilaImporteMeta(
                etiqueta = "Saldo acumulado",
                monto = saldo.saldoAcumuladoCentimos
            )

            if (esDashboard) {

                FilaImporteMeta(
                    etiqueta = "Reservado para metas",
                    monto = saldo.reservadoCentimos
                )

            } else {

                FilaImporteMeta(
                    etiqueta = "Saldo disponible",
                    monto = saldo.saldoDisponibleCentimos
                )
            }

            Text(
                text = "${resumen.cantidadActivas} en progreso · " +
                        "${resumen.cantidadCompletadas} completadas",

                style = MaterialTheme.typography.bodySmall
            )

            if (esDashboard && periodo != null) {

                Text(
                    text = periodo,

                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (!esDashboard) {

                FilaImporteMeta(
                    etiqueta = "Pendiente por ahorrar",
                    monto = resumen.totalPendienteCentimos
                )
            }

            if (saldo.tieneDeficit) {

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer,
                        contentColor =
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {

                    Text(
                        text = "Tus gastos y reservas superan " +
                                "el saldo acumulado. Revisa tus reservas.",

                        modifier = Modifier.padding(12.dp),

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaImporteMeta(
    etiqueta: String,
    monto: Long
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = etiqueta,

            modifier = Modifier.weight(1f),

            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = MonedaUtils.formatear(monto),

            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// TARJETA INDIVIDUAL
// ==========================================

@Composable
fun MetaAhorroItem(
    detalle: MetaAhorroDetalle,
    fechaActual: LocalDate,
    habilitado: Boolean = true,
    onAgregar: () -> Unit,
    onRetirar: () -> Unit,
    onEditar: () -> Unit,
    onCancelar: () -> Unit
) {

    val meta = detalle.meta
    val progreso = detalle.progreso

    val color = when {

        detalle.estaCancelada ->
            MaterialTheme.colorScheme.onSurfaceVariant

        detalle.estaCompletada ->
            MaterialTheme.colorScheme.tertiary

        else ->
            MaterialTheme.colorScheme.primary
    }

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
                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color.copy(alpha = 0.15f),
                            MaterialTheme.shapes.medium
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = if (detalle.estaCompletada) {
                            "✓"
                        } else {
                            "S/"
                        },
                        color = color,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = meta.nombre,

                        style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = detalle.estadoVisible,

                        color = color,

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            meta.descripcion?.let {

                Text(
                    text = it,

                    style = MaterialTheme.typography.bodyMedium,

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = meta.fechaObjetivo?.let {

                    "Fecha límite: " + it.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    )

                } ?: "Sin fecha límite",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (detalle.estaVencida(fechaActual)) {

                Text(
                    text = "Fecha límite vencida",

                    color = MaterialTheme.colorScheme.error,

                    fontWeight = FontWeight.SemiBold,

                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = MonedaUtils.formatear(
                        meta.montoActualCentimos
                    ),

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography.titleLarge,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f%%",
                        progreso.porcentajeAvance
                    ),

                    color = color,

                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Objetivo: " + MonedaUtils.formatear(
                    meta.montoObjetivoCentimos
                ),

                style = MaterialTheme.typography.bodyMedium
            )

            LinearProgressIndicator(
                progress = { progreso.progresoVisual },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),

                color = color,

                trackColor =
                    MaterialTheme.colorScheme.surfaceVariant
            )

            Text(
                text = when {

                    detalle.estaCancelada ->
                        "Ahorro histórico. El dinero ya fue liberado."

                    detalle.estaCompletada ->
                        "¡Objetivo alcanzado! Tu dinero sigue reservado."

                    else ->
                        "Faltan " + MonedaUtils.formatear(
                            progreso.faltanteCentimos
                        )
                },

                color = color,

                style = MaterialTheme.typography.bodySmall
            )

            if (!detalle.estaCancelada) {

                if (!detalle.estaCompletada) {

                    MoniActionButton(
                        texto = "+ Agregar ahorro",
                        habilitado = habilitado,
                        onClick = onAgregar
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.End
                ) {

                    TextButton(
                        onClick = onRetirar,

                        enabled = habilitado &&
                                meta.montoActualCentimos > 0L
                    ) {

                        Text("Retirar")
                    }

                    TextButton(
                        onClick = onEditar,
                        enabled = habilitado
                    ) {

                        Text("Editar")
                    }

                    TextButton(
                        onClick = onCancelar,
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
}

// ==========================================
// RESUMEN DE METAS PARA EL DASHBOARD
// ==========================================

@Composable
fun TarjetaMetaPrincipalDashboard(

    resumen: MetaAhorroResumen,

    onVerMetas: () -> Unit

) {

    val metaPrincipal =
        resumen.metasActivas.firstOrNull()

    Column(
        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        MoniSectionHeader(

            titulo = "Metas de ahorro",

            textoAccion = "Ver todas",

            onAccion = onVerMetas
        )

        if (metaPrincipal == null) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = MaterialTheme.shapes.large,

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
                        text = "No tienes metas en progreso",

                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Crea una meta y comienza a ahorrar para tus objetivos.",

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )

                    TextButton(
                        onClick = onVerMetas
                    ) {

                        Text("Ir a metas de ahorro")
                    }
                }
            }

        } else {

            val meta = metaPrincipal.meta

            val progreso = metaPrincipal.progreso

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
                        Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(

                                    MaterialTheme.colorScheme
                                        .primaryContainer,

                                    MaterialTheme.shapes.medium
                                ),

                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "S/",

                                color = MaterialTheme.colorScheme
                                    .onPrimaryContainer,

                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = meta.nombre,

                                style = MaterialTheme.typography
                                    .titleMedium,

                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "En progreso",

                                style = MaterialTheme.typography
                                    .bodySmall,

                                color = MaterialTheme.colorScheme
                                    .primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = MonedaUtils.formatear(
                                meta.montoActualCentimos
                            ),

                            modifier = Modifier.weight(1f),

                            style = MaterialTheme.typography
                                .titleLarge,

                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = String.format(

                                Locale.US,

                                "%.1f%%",

                                progreso.porcentajeAvance
                            ),

                            color = MaterialTheme.colorScheme
                                .primary,

                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LinearProgressIndicator(

                        progress = {
                            progreso.progresoVisual
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),

                        color = MaterialTheme.colorScheme.primary,

                        trackColor = MaterialTheme.colorScheme
                            .surfaceVariant
                    )

                    Text(
                        text = "Objetivo: " +
                                MonedaUtils.formatear(
                                    meta.montoObjetivoCentimos
                                ),

                        style = MaterialTheme.typography
                            .bodySmall
                    )

                    Text(
                        text = "Faltan " +
                                MonedaUtils.formatear(
                                    progreso.faltanteCentimos
                                ),

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = MaterialTheme.colorScheme
                            .primary
                    )
                }
            }
        }
    }
}