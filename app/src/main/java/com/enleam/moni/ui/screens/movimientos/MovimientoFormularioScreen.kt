package com.enleam.moni.ui.screens.movimientos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.*
import com.enleam.moni.viewmodel.MovimientoFormularioViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val metodosPago = listOf(
    "Efectivo",
    "Yape",
    "Plin",
    "Tarjeta de débito",
    "Tarjeta de crédito",
    "Transferencia bancaria",
    "Otro",
    "Sin especificar"
)

@Composable
fun MovimientoFormularioScreen(
    usuario: UsuarioSesion,
    movimientoId: Long? = null,
    onVolver: () -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(
        context,
        usuario.usuarioId,
        movimientoId
    ) {

        MovimientoFormularioViewModel.factory(
            context = context,
            usuarioId = usuario.usuarioId,
            movimientoId = movimientoId
        )
    }

    val formularioViewModel: MovimientoFormularioViewModel =
        viewModel(
            key = "formulario_${usuario.usuarioId}_${movimientoId ?: 0}",
            factory = factory
        )

    val estado by formularioViewModel.uiState
        .collectAsStateWithLifecycle()

    var mostrarCalendario by remember {
        mutableStateOf(false)
    }

    var mostrarConfirmacionEliminar by remember {
        mutableStateOf(false)
    }

    val habilitado = estado.formularioHabilitado

    BackHandler {

        if (!estado.procesando) {
            onVolver()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        MoniHeader(
            titulo = if (estado.esEdicion) {
                "Editar movimiento"
            } else {
                "Nuevo movimiento"
            },

            subtitulo = if (estado.esEdicion) {
                "Modifica los datos del movimiento"
            } else {
                "Registra un ingreso o gasto"
            },

            onVolver = {
                if (!estado.procesando) {
                    onVolver()
                }
            }
        )

        when {

            estado.cargando -> {

                MoniLoading(
                    mensaje = "Cargando formulario..."
                )
            }

            estado.errorCarga -> {

                MoniEmptyState(
                    titulo = "No se pudo cargar el formulario",
                    descripcion = estado.error
                        ?: "Inténtalo nuevamente",
                    simbolo = "!",
                    textoAccion = "Reintentar",
                    onAccion = {
                        formularioViewModel.reintentar()
                    }
                )
            }

            else -> {

                // Tipo de movimiento
                Text(
                    text = "Tipo de movimiento",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    BotonTipoMovimiento(
                        tipo = TipoMovimiento.INGRESO,
                        seleccionado =
                            estado.tipo == TipoMovimiento.INGRESO,
                        habilitado = habilitado,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            formularioViewModel.cambiarTipo(
                                TipoMovimiento.INGRESO
                            )
                        }
                    )

                    BotonTipoMovimiento(
                        tipo = TipoMovimiento.GASTO,
                        seleccionado =
                            estado.tipo == TipoMovimiento.GASTO,
                        habilitado = habilitado,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            formularioViewModel.cambiarTipo(
                                TipoMovimiento.GASTO
                            )
                        }
                    )
                }

                // Monto
                OutlinedTextField(
                    value = estado.monto,
                    onValueChange =
                        formularioViewModel::cambiarMonto,
                    label = {
                        Text("Monto")
                    },
                    placeholder = {
                        Text("0.00")
                    },
                    prefix = {
                        Text("S/ ")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle =
                        MaterialTheme.typography.headlineMedium,
                    singleLine = true,
                    enabled = habilitado,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                // Categoria
                SelectorFormulario(
                    etiqueta = "Categoría",

                    valor = estado.categoriaSeleccionada?.let {
                        if (it.activo) {
                            it.nombre
                        } else {
                            "${it.nombre} (inactiva)"
                        }
                    } ?: "Seleccionar categoría",

                    opciones = estado.categoriasDisponibles.map {
                        it.categoriaId to if (it.activo) {
                            it.nombre
                        } else {
                            "${it.nombre} (inactiva)"
                        }
                    },

                    habilitado = habilitado,

                    onSeleccionar =
                        formularioViewModel::cambiarCategoria
                )

                if (estado.categoriasDisponibles.isEmpty()) {

                    Text(
                        text = "No tienes categorías disponibles para este tipo de movimiento.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Fecha
                Text(
                    text = "Fecha",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedButton(
                    onClick = {
                        mostrarCalendario = true
                    },
                    enabled = habilitado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {

                    Text(
                        text = estado.fecha.format(
                            DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                            )
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Text("Cambiar")
                }

                // Aviso para movimientos retroactivos
                if (
                    YearMonth.from(estado.fecha) !=
                    YearMonth.now()
                ) {

                    Text(
                        text = "Este movimiento pertenece a otro mes y no aparecerá en el listado actual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )
                }

                // Metodo de pago
                val opcionesPago = (
                        metodosPago + estado.metodoPago
                        ).distinct()

                SelectorFormulario(
                    etiqueta = "Método de pago",
                    valor = estado.metodoPago,
                    opciones = opcionesPago.map {
                        it to it
                    },
                    habilitado = habilitado,
                    onSeleccionar =
                        formularioViewModel::cambiarMetodoPago
                )

                // Descripcion
                OutlinedTextField(
                    value = estado.descripcion,
                    onValueChange =
                        formularioViewModel::cambiarDescripcion,
                    label = {
                        Text("Descripción (opcional)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    enabled = habilitado,
                    supportingText = {
                        Text("${estado.descripcion.length}/200")
                    }
                )

                // Mensaje de error
                estado.error?.let { error ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme
                                    .errorContainer,

                            contentColor =
                                MaterialTheme.colorScheme
                                    .onErrorContainer
                        )
                    ) {

                        Text(
                            text = error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                // Guardar o actualizar
                MoniActionButton(
                    texto = if (estado.esEdicion) {
                        "Guardar cambios"
                    } else {
                        "Guardar movimiento"
                    },
                    habilitado = habilitado &&
                            estado.monto.isNotBlank() &&
                            estado.categoriaSeleccionada != null,
                    procesando = estado.procesando,
                    onClick = {
                        formularioViewModel.guardar()
                    }
                )

                // Eliminar movimiento existente
                if (estado.esEdicion) {

                    OutlinedButton(
                        onClick = {
                            mostrarConfirmacionEliminar = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = habilitado,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor =
                                MaterialTheme.colorScheme.error
                        )
                    ) {

                        Text("Eliminar movimiento")
                    }
                }

                TextButton(
                    onClick = onVolver,
                    enabled = habilitado,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Cancelar")
                }
            }
        }
    }

    // Calendario
    if (mostrarCalendario && habilitado) {

        CalendarioMovimiento(
            fechaSeleccionada = estado.fecha,

            onSeleccionar = { fecha ->

                formularioViewModel.cambiarFecha(fecha)

                mostrarCalendario = false
            },

            onCancelar = {
                mostrarCalendario = false
            }
        )
    }

    // Confirmacion de eliminacion
    if (mostrarConfirmacionEliminar && habilitado) {

        MoniConfirmDialog(
            titulo = "Eliminar movimiento",

            mensaje = "¿Estás seguro de que deseas eliminar " +
                    "este movimiento? Tus indicadores financieros " +
                    "se actualizarán automáticamente.",

            textoConfirmar = "Eliminar",

            accionPeligrosa = true,

            onConfirmar = {

                mostrarConfirmacionEliminar = false

                formularioViewModel.eliminar()
            },

            onCancelar = {
                mostrarConfirmacionEliminar = false
            }
        )
    }

    // Confirmacion de operacion exitosa
    estado.resultado?.let { resultado ->

        AlertDialog(
            onDismissRequest = onVolver,

            title = {
                Text("Operación exitosa")
            },

            text = {
                Text(resultado)
            },

            confirmButton = {

                TextButton(
                    onClick = onVolver
                ) {

                    Text("Aceptar")
                }
            }
        )
    }
}

// ==========================================
// BOTON PARA INGRESOS Y GASTOS
// ==========================================

@Composable
private fun BotonTipoMovimiento(
    tipo: TipoMovimiento,
    seleccionado: Boolean,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val esIngreso = tipo == TipoMovimiento.INGRESO

    val color = if (esIngreso) {

        MaterialTheme.colorScheme.tertiary

    } else {

        MaterialTheme.colorScheme.error
    }

    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.heightIn(min = 64.dp),

        shape = MaterialTheme.shapes.large,

        colors = ButtonDefaults.outlinedButtonColors(

            containerColor = if (seleccionado) {
                color.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surface
            },

            contentColor = color
        )
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = if (esIngreso) "↙" else "↗",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (esIngreso) "Ingreso" else "Gasto"
            )
        }
    }
}

// ==========================================
// SELECTOR DESPLEGABLE REUTILIZABLE
// ==========================================

@Composable
private fun <T> SelectorFormulario(
    etiqueta: String,
    valor: String,
    opciones: List<Pair<T, String>>,
    habilitado: Boolean,
    onSeleccionar: (T) -> Unit
) {

    var expandido by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Text(
            text = etiqueta,
            style = MaterialTheme.typography.titleMedium
        )

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = {
                    expandido = true
                },
                enabled = habilitado && opciones.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {

                Text(
                    text = valor,
                    modifier = Modifier.weight(1f)
                )

                Text("▾")
            }

            DropdownMenu(
                expanded = expandido && habilitado,

                onDismissRequest = {
                    expandido = false
                },

                modifier = Modifier.heightIn(max = 320.dp)
            ) {

                opciones.forEach { (id, nombre) ->

                    DropdownMenuItem(
                        text = {
                            Text(nombre)
                        },

                        onClick = {

                            onSeleccionar(id)

                            expandido = false
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// CALENDARIO PARA SELECCIONAR FECHA
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarioMovimiento(
    fechaSeleccionada: LocalDate,
    onSeleccionar: (LocalDate) -> Unit,
    onCancelar: () -> Unit
) {

    val hoy = LocalDate.now()

    val hoyMillis = hoy
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val fechaInicialMillis = fechaSeleccionada
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val fechasPermitidas = remember(hoyMillis) {

        object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {

                return utcTimeMillis <= hoyMillis
            }

            override fun isSelectableYear(
                year: Int
            ): Boolean {

                return year <= hoy.year
            }
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = fechaInicialMillis,

        yearRange = minOf(
            1900,
            fechaSeleccionada.year
        )..maxOf(
            hoy.year,
            fechaSeleccionada.year
        ),

        selectableDates = fechasPermitidas
    )

    DatePickerDialog(
        onDismissRequest = onCancelar,

        confirmButton = {

            TextButton(
                enabled = datePickerState.selectedDateMillis
                    ?.let { it <= hoyMillis } == true,

                onClick = {

                    datePickerState.selectedDateMillis
                        ?.let { millis ->

                            val fecha = Instant
                                .ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            onSeleccionar(fecha)
                        }
                }
            ) {

                Text("Aceptar")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancelar
            ) {

                Text("Cancelar")
            }
        }
    ) {

        DatePicker(
            state = datePickerState
        )
    }
}