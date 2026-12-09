package com.enleam.moni.ui.screens.historial

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.domain.models.ReporteMensual
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.*
import com.enleam.moni.util.MonedaUtils
import com.enleam.moni.viewmodel.FiltroHistorial
import com.enleam.moni.viewmodel.HistorialViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistorialScreen(

    usuario: UsuarioSesion,

    onVolver: () -> Unit,

    onEditarMovimiento: (Long) -> Unit

) {

    val context = LocalContext.current.applicationContext

    val factory = remember(
        context,
        usuario.usuarioId
    ) {

        HistorialViewModel.factory(

            context = context,

            usuarioId = usuario.usuarioId
        )
    }

    val historialViewModel: HistorialViewModel =
        viewModel(

            key = "historial_${usuario.usuarioId}",

            factory = factory
        )

    val estado by historialViewModel.uiState
        .collectAsStateWithLifecycle()

    var mostrarSelector by rememberSaveable {

        mutableStateOf(false)
    }

    val locale = Locale.forLanguageTag("es-PE")

    val formatoFecha = remember {

        DateTimeFormatter.ofPattern(

            "dd 'de' MMMM 'de' yyyy",

            locale
        )
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        historialViewModel.actualizarFecha()
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // Encabezado
        item {

            MoniHeader(

                titulo = "Historial",

                subtitulo =
                    "Consulta tus movimientos anteriores",

                onVolver = onVolver
            )
        }

        // Selector de periodo
        item {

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

                            onClick =
                                historialViewModel::mesAnterior,

                            enabled = estado.puedeRetroceder
                        ) {

                            Text("‹")
                        }

                        TextButton(

                            onClick = {

                                mostrarSelector = true
                            },

                            modifier = Modifier.weight(1f)
                        ) {

                            Text(

                                text = formatearPeriodoReporte(
                                    estado.periodo
                                ),

                                style = MaterialTheme.typography
                                    .titleMedium,

                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        TextButton(

                            onClick =
                                historialViewModel::mesSiguiente,

                            enabled = estado.puedeAvanzar
                        ) {

                            Text("›")
                        }
                    }

                    Text(

                        text = "Pulsa el mes para elegir otro periodo",

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )

                    if (
                        estado.periodo ==
                        estado.ultimoPeriodo
                    ) {

                        Text(

                            text = "Último mes cerrado",

                            modifier = Modifier.padding(8.dp),

                            style = MaterialTheme.typography
                                .bodySmall
                        )

                    } else {

                        TextButton(

                            onClick =
                                historialViewModel::irUltimoPeriodo
                        ) {

                            Text("Ir al último mes cerrado")
                        }
                    }
                }
            }
        }

        when {

            estado.cargando -> {

                item {

                    MoniLoading(
                        mensaje = "Cargando historial..."
                    )
                }
            }

            estado.error != null -> {

                item {

                    MoniEmptyState(

                        titulo = "No se pudo cargar el historial",

                        descripcion = estado.error ?: "",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion =
                            historialViewModel::reintentar
                    )
                }
            }

            else -> {

                // Resumen financiero del mes
                item {

                    TarjetaResumenHistorial(
                        resumen = estado.resumen
                    )
                }

                // Buscador
                item {

                    OutlinedTextField(

                        value = estado.busqueda,

                        onValueChange =
                            historialViewModel::cambiarBusqueda,

                        label = {

                            Text("Buscar movimiento")
                        },

                        placeholder = {

                            Text("Categoría, descripción o monto")
                        },

                        modifier = Modifier.fillMaxWidth(),

                        singleLine = true,

                        trailingIcon = {

                            if (estado.busqueda.isNotEmpty()) {

                                TextButton(

                                    onClick = {

                                        historialViewModel
                                            .cambiarBusqueda("")
                                    }
                                ) {

                                    Text("×")
                                }
                            }
                        }
                    )
                }

                // Filtros de tipo
                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        FiltroHistorial.entries.forEach { filtro ->

                            FilterChip(

                                selected = estado.filtro == filtro,

                                onClick = {

                                    historialViewModel
                                        .seleccionarFiltro(filtro)
                                },

                                modifier = Modifier.weight(1f),

                                label = {

                                    Box(

                                        modifier =
                                            Modifier.fillMaxWidth(),

                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Text(

                                            text = filtro.etiqueta,

                                            style =
                                                MaterialTheme.typography
                                                    .labelSmall,

                                            maxLines = 1
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                // Encabezado del listado
                item {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text = "Movimientos del periodo",

                            modifier = Modifier.weight(1f),

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.SemiBold
                        )

                        Text(

                            text = if (estado.tieneFiltros) {

                                "${estado.cantidadFiltrada} de " +
                                        "${estado.cantidadTotal}"

                            } else if (
                                estado.cantidadTotal == 1
                            ) {

                                "1 registro"

                            } else {

                                "${estado.cantidadTotal} registros"
                            },

                            style =
                                MaterialTheme.typography.bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                if (estado.tieneFiltros) {

                    item {

                        TextButton(

                            onClick =
                                historialViewModel::limpiarFiltros
                        ) {

                            Text("Limpiar filtros")
                        }
                    }
                }

                // Estado vacio
                if (estado.movimientosFiltrados.isEmpty()) {

                    item {

                        MoniEmptyState(

                            titulo = if (estado.cantidadTotal == 0) {

                                "Sin movimientos en este mes"

                            } else {

                                "No se encontraron resultados"
                            },

                            descripcion = if (
                                estado.cantidadTotal == 0
                            ) {

                                "Selecciona otro periodo para consultar tus registros."

                            } else {

                                "Prueba con otra búsqueda o cambia los filtros."
                            },

                            simbolo = "S/"
                        )
                    }

                } else {

                    // Agrupar movimientos por fecha
                    estado.movimientosAgrupados.forEach {
                            (fecha, movimientos) ->

                        item(
                            key = "fecha_$fecha"
                        ) {

                            Text(

                                text = fecha.format(formatoFecha),

                                modifier = Modifier.padding(
                                    top = 8.dp
                                ),

                                style = MaterialTheme.typography
                                    .labelLarge,

                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            )
                        }

                        items(

                            items = movimientos,

                            key = {

                                "movimiento_" +
                                        it.movimiento.movimientoId
                            }

                        ) { item ->

                            MovimientoItem(

                                movimiento = item.movimiento,

                                nombreCategoria =
                                    item.nombreCategoria,

                                colorCategoria =
                                    item.colorCategoria,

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

    // Abrir selector directo de mes y anio
    if (mostrarSelector) {

        SelectorMesHistorialDialog(

            periodo = estado.periodo,

            ultimoPeriodo = estado.ultimoPeriodo,

            onSeleccionar = {

                historialViewModel.seleccionarPeriodo(it)

                mostrarSelector = false
            },

            onCancelar = {

                mostrarSelector = false
            }
        )
    }
}

// ==========================================
// RESUMEN FINANCIERO HISTORICO
// ==========================================

@Composable
private fun TarjetaResumenHistorial(

    resumen: ReporteMensual

) {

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

                text = "Balance del periodo",

                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(

                text = MonedaUtils.formatear(
                    resumen.balanceCentimos
                ),

                style =
                    MaterialTheme.typography.displaySmall,

                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(

                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            FilaImporteHistorial(

                etiqueta = "Ingresos",

                monto = resumen.ingresosCentimos
            )

            FilaImporteHistorial(

                etiqueta = "Gastos",

                monto = resumen.gastosCentimos
            )

            Text(

                text = if (
                    resumen.cantidadMovimientos == 1
                ) {

                    "1 movimiento registrado"

                } else {

                    "${resumen.cantidadMovimientos} movimientos registrados"
                },

                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun FilaImporteHistorial(

    etiqueta: String,

    monto: Long

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(

            text = etiqueta,

            modifier = Modifier.weight(1f)
        )

        Text(

            text = MonedaUtils.formatear(monto),

            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// SELECTOR DIRECTO DE MES Y ANIO
// ==========================================

@Composable
private fun SelectorMesHistorialDialog(

    periodo: YearMonth,

    ultimoPeriodo: YearMonth,

    onSeleccionar: (YearMonth) -> Unit,

    onCancelar: () -> Unit

) {

    var anio by rememberSaveable(periodo) {

        mutableStateOf(
            periodo.year.toString()
        )
    }

    var mesSeleccionado by rememberSaveable(periodo) {

        mutableStateOf(
            periodo.monthValue
        )
    }

    val anioNumero = anio.toIntOrNull()

    val anioValido = anioNumero != null &&
            anioNumero in 1900..ultimoPeriodo.year

    val seleccion = if (
        anioValido && anioNumero != null
    ) {

        YearMonth.of(
            anioNumero,
            mesSeleccionado
        )

    } else {

        null
    }

    val seleccionValida = seleccion != null &&
            seleccion <= ultimoPeriodo

    val nombresMeses = listOf(

        "Ene", "Feb", "Mar",

        "Abr", "May", "Jun",

        "Jul", "Ago", "Sep",

        "Oct", "Nov", "Dic"
    )

    AlertDialog(

        onDismissRequest = onCancelar,

        title = {

            Text("Seleccionar periodo")
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(

                    value = anio,

                    onValueChange = { valor ->

                        if (
                            valor.length <= 4 &&
                            valor.all { it in '0'..'9' }
                        ) {

                            anio = valor
                        }
                    },

                    label = {

                        Text("Año")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    keyboardOptions = KeyboardOptions(

                        keyboardType = KeyboardType.Number
                    )
                )

                // Mostrar los doce meses
                nombresMeses.chunked(3)
                    .forEachIndexed { fila, meses ->

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            meses.forEachIndexed {
                                    columna, nombre ->

                                val numeroMes =
                                    fila * 3 + columna + 1

                                val habilitado =
                                    anioValido &&
                                            anioNumero != null &&
                                            YearMonth.of(
                                                anioNumero,
                                                numeroMes
                                            ) <= ultimoPeriodo

                                FilterChip(

                                    selected =
                                        mesSeleccionado == numeroMes,

                                    onClick = {

                                        mesSeleccionado = numeroMes
                                    },

                                    enabled = habilitado,

                                    modifier = Modifier.weight(1f),

                                    label = {

                                        Text(nombre)
                                    }
                                )
                            }
                        }
                    }

                if (!seleccionValida) {

                    Text(

                        text = "Selecciona un mes anterior al actual.",

                        color = MaterialTheme.colorScheme.error,

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                enabled = seleccionValida,

                onClick = {

                    seleccion?.let(onSeleccionar)
                }
            ) {

                Text("Consultar")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancelar
            ) {

                Text("Cancelar")
            }
        }
    )
}