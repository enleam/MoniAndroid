package com.enleam.moni.ui.screens.movimientos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.domain.models.FiltroMovimiento
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.MoniHeader
import com.enleam.moni.ui.components.MoniEmptyState
import com.enleam.moni.ui.components.MoniLoading
import com.enleam.moni.ui.components.MovimientoItem
import com.enleam.moni.ui.components.ResumenIngresosGastos
import com.enleam.moni.ui.components.TarjetaBalanceMensual
import com.enleam.moni.viewmodel.MovimientosViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

import com.enleam.moni.ui.components.MoniActionButton

@Composable
fun MovimientosScreen(
    usuario: UsuarioSesion,
    onNuevoMovimiento: () -> Unit,
    onEditarMovimiento: (Long) -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(context, usuario.usuarioId) {

        MovimientosViewModel.factory(

            context = context,

            usuarioId = usuario.usuarioId
        )
    }

    val movimientosViewModel: MovimientosViewModel =
        viewModel(

            key = "movimientos_${usuario.usuarioId}",

            factory = factory
        )

    val estado by movimientosViewModel.uiState
        .collectAsStateWithLifecycle()

    // Actualizar la fecha al regresar a la pantalla
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        movimientosViewModel.actualizarFecha()
    }

    val locale = Locale.forLanguageTag("es-PE")

    val periodo = estado.fechaActual
        .format(
            DateTimeFormatter.ofPattern(
                "MMMM yyyy",
                locale
            )
        )
        .replaceFirstChar {

            it.titlecase(locale)
        }

    val formatoFecha = DateTimeFormatter.ofPattern(
        "EEEE, d 'de' MMMM",
        locale
    )

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        // Encabezado
        item {

            MoniHeader(

                titulo = "Movimientos",

                subtitulo = periodo
            )
        }

        // Registrar un nuevo movimiento
        item {

            MoniActionButton(
                texto = "+ Nuevo movimiento",
                onClick = onNuevoMovimiento
            )
        }

        when {

            // Estado de carga
            estado.cargando -> {

                item {

                    MoniLoading(
                        mensaje = "Cargando movimientos..."
                    )
                }
            }

            // Estado de error
            estado.error != null -> {

                item {

                    MoniEmptyState(

                        titulo = "No se pudieron cargar los movimientos",

                        descripcion = estado.error
                            ?: "Inténtalo nuevamente",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion = {

                            movimientosViewModel.reintentar()
                        }
                    )
                }
            }

            // Mostrar datos financieros
            else -> {

                item {

                    ResumenIngresosGastos(
                        resumen = estado.resumen
                    )
                }

                item {

                    TarjetaBalanceMensual(
                        resumen = estado.resumen
                    )
                }

                // Filtros por tipo de movimiento
                item {

                    FiltrosMovimientos(

                        filtroSeleccionado = estado.filtro,

                        onSeleccionarFiltro = { filtro ->

                            movimientosViewModel
                                .seleccionarFiltro(filtro)
                        }
                    )
                }

                // Cantidad de movimientos mostrados
                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text = "Movimientos del mes",

                            style = MaterialTheme.typography
                                .titleMedium,

                            fontWeight = FontWeight.SemiBold,

                            modifier = Modifier.weight(1f)
                        )

                        Text(

                            text = "${estado.movimientosFiltrados.size} registros",

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                // Estado vacio
                if (estado.movimientosFiltrados.isEmpty()) {

                    item {

                        val titulo = when (estado.filtro) {

                            FiltroMovimiento.TODOS ->
                                "Aún no tienes movimientos"

                            FiltroMovimiento.INGRESOS ->
                                "No tienes ingresos este mes"

                            FiltroMovimiento.GASTOS ->
                                "No tienes gastos este mes"
                        }

                        val descripcion =
                            if (estado.movimientos.isEmpty()) {

                                "Aquí aparecerán los ingresos y gastos que registres durante este mes."

                            } else {

                                "No existen movimientos para el filtro seleccionado."
                            }

                        MoniEmptyState(

                            titulo = titulo,

                            descripcion = descripcion,

                            simbolo = "S/"
                        )
                    }

                } else {

                    // Mostrar movimientos agrupados por fecha
                    estado.movimientosAgrupados
                        .toSortedMap(
                            compareByDescending { it }
                        )
                        .forEach { (fecha, movimientos) ->

                            item(
                                key = "fecha_$fecha"
                            ) {

                                Text(

                                    text = fecha
                                        .format(formatoFecha)
                                        .replaceFirstChar {

                                            it.titlecase(locale)
                                        },

                                    style = MaterialTheme
                                        .typography.titleSmall,

                                    color = MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant,

                                    fontWeight =
                                        FontWeight.SemiBold,

                                    modifier = Modifier.padding(
                                        top = 8.dp
                                    )
                                )
                            }

                            items(

                                items = movimientos,

                                key = {
                                    it.movimiento.movimientoId
                                }

                            ) { item ->

                                MovimientoItem(
                                    movimiento = item.movimiento,

                                    nombreCategoria = item.nombreCategoria,

                                    colorCategoria = item.colorCategoria,

                                    onClick = {

                                        onEditarMovimiento(
                                            item.movimiento.movimientoId
                                        )
                                    }
                                )
                            }
                        }
                }
            }
        }

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }
}

// Componente para seleccionar los filtros
@Composable
private fun FiltrosMovimientos(

    filtroSeleccionado: FiltroMovimiento,

    onSeleccionarFiltro: (FiltroMovimiento) -> Unit

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        FiltroMovimiento.entries.forEach { filtro ->

            FilterChip(

                selected =
                    filtroSeleccionado == filtro,

                onClick = {

                    onSeleccionarFiltro(filtro)
                },

                label = {

                    Box(

                        modifier = Modifier.fillMaxWidth(),

                        contentAlignment = Alignment.Center
                    ) {

                        Text(

                            text = filtro.etiqueta,

                            maxLines = 1
                        )
                    }
                },

                modifier = Modifier.weight(1f),

                colors = FilterChipDefaults.filterChipColors(

                    selectedContainerColor =
                        MaterialTheme.colorScheme
                            .secondaryContainer,

                    selectedLabelColor =
                        MaterialTheme.colorScheme
                            .primary
                )
            )
        }
    }
}