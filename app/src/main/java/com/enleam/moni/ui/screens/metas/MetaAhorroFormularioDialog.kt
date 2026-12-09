package com.enleam.moni.ui.screens.metas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.enleam.moni.util.MonedaUtils
import com.enleam.moni.viewmodel.MetasAhorroUiState
import com.enleam.moni.viewmodel.TipoOperacionAhorro
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

// ==========================================
// FORMULARIO DE CREACION Y EDICION
// ==========================================

@Composable
fun MetaAhorroFormularioDialog(
    estado: MetasAhorroUiState,
    onNombreChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onObjetivoChange: (String) -> Unit,
    onFechaChange: (LocalDate?) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {

    val formulario = estado.formulario ?: return

    var mostrarCalendario by remember {
        mutableStateOf(false)
    }

    AlertDialog(

        onDismissRequest = {
            if (!estado.procesando) onCancelar()
        },

        title = {

            Text(
                if (formulario.esEdicion) {
                    "Editar meta"
                } else {
                    "Nueva meta"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                OutlinedTextField(
                    value = formulario.nombre,
                    onValueChange = onNombreChange,
                    label = { Text("Nombre de la meta") },
                    placeholder = { Text("Ej. Nueva laptop") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !estado.procesando,

                    supportingText = {
                        Text("${formulario.nombre.length}/80")
                    }
                )

                OutlinedTextField(
                    value = formulario.objetivo,
                    onValueChange = onObjetivoChange,
                    label = { Text("Monto objetivo") },
                    prefix = { Text("S/ ") },
                    placeholder = { Text("0.00") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !estado.procesando,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                if (formulario.esEdicion) {

                    Text(
                        text = "Actualmente ahorrado: " +
                                MonedaUtils.formatear(
                                    formulario.ahorradoCentimos
                                ),

                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "El objetivo no puede ser inferior " +
                                "al ahorro acumulado.",

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )
                }

                Text(
                    text = "Fecha límite (opcional)",

                    style = MaterialTheme.typography.titleSmall
                )

                OutlinedButton(
                    onClick = {
                        mostrarCalendario = true
                    },

                    enabled = !estado.procesando,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = formulario.fechaLimite?.format(
                            DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                            )
                        ) ?: "Seleccionar fecha"
                    )
                }

                if (formulario.fechaLimite != null) {

                    TextButton(
                        onClick = {
                            onFechaChange(null)
                        },

                        enabled = !estado.procesando
                    ) {

                        Text("Quitar fecha límite")
                    }
                }

                OutlinedTextField(
                    value = formulario.descripcion,
                    onValueChange = onDescripcionChange,

                    label = {
                        Text("Descripción (opcional)")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    minLines = 2,
                    maxLines = 4,

                    enabled = !estado.procesando,

                    supportingText = {
                        Text("${formulario.descripcion.length}/200")
                    }
                )

                Text(
                    text = "Crear una meta no modifica tu saldo. " +
                            "Podrás agregar dinero después.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                estado.error?.let {

                    Text(
                        text = it,

                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.procesando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onGuardar,

                enabled = !estado.procesando &&
                        !estado.cargando &&
                        estado.errorCarga == null &&
                        formulario.nombre.isNotBlank() &&
                        formulario.objetivo.isNotBlank()
            ) {

                Text(
                    if (formulario.esEdicion) {
                        "Guardar cambios"
                    } else {
                        "Crear meta"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancelar,
                enabled = !estado.procesando
            ) {

                Text("Cancelar")
            }
        }
    )

    if (mostrarCalendario && !estado.procesando) {

        CalendarioMeta(
            fechaSeleccionada = formulario.fechaLimite,

            onSeleccionar = {

                onFechaChange(it)

                mostrarCalendario = false
            },

            onCancelar = {
                mostrarCalendario = false
            }
        )
    }
}

// ==========================================
// FORMULARIO DE APORTES Y RETIROS
// ==========================================

@Composable
fun OperacionAhorroDialog(
    estado: MetasAhorroUiState,
    onMontoChange: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {

    val operacion = estado.operacion ?: return

    val detalle = estado.metaOperacion ?: return

    val esAporte =
        operacion.tipo == TipoOperacionAhorro.APORTE

    val monto = operacion.obtenerMontoCentimos()

    val maximo = estado.montoMaximoOperacion

    val montoValido = monto != null &&
            monto <= maximo

    AlertDialog(

        onDismissRequest = {

            if (!estado.procesando) onCancelar()
        },

        title = {

            Text(
                if (esAporte) {
                    "Agregar ahorro"
                } else {
                    "Retirar ahorro"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = detalle.meta.nombre,

                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Ahorro actual: " +
                            MonedaUtils.formatear(
                                detalle.meta.montoActualCentimos
                            )
                )

                Text(
                    text = if (esAporte) {
                        "Máximo para aportar: "
                    } else {
                        "Máximo para retirar: "
                    } + MonedaUtils.formatear(maximo),

                    color = MaterialTheme.colorScheme.primary,

                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = operacion.monto,
                    onValueChange = onMontoChange,

                    label = { Text("Monto") },

                    prefix = { Text("S/ ") },

                    placeholder = { Text("0.00") },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    enabled = !estado.procesando
                )

                if (
                    monto != null &&
                    monto > maximo
                ) {

                    Text(
                        text = "El monto supera el máximo permitido.",

                        color = MaterialTheme.colorScheme.error,

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (
                    monto != null &&
                    montoValido
                ) {

                    val nuevoAhorro =
                        if (esAporte) {

                            detalle.meta.montoActualCentimos + monto

                        } else {

                            detalle.meta.montoActualCentimos - monto
                        }

                    val nuevoSaldo =
                        if (esAporte) {

                            Math.subtractExact(
                                estado.resumen.saldo
                                    .saldoDisponibleCentimos,
                                monto
                            )

                        } else {

                            Math.addExact(
                                estado.resumen.saldo
                                    .saldoDisponibleCentimos,
                                monto
                            )
                        }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surface
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text("Resultado estimado")

                            Text(
                                text = "Nuevo ahorro: " +
                                        MonedaUtils.formatear(
                                            nuevoAhorro
                                        )
                            )

                            Text(
                                text = "Nuevo saldo disponible: " +
                                        MonedaUtils.formatear(
                                            nuevoSaldo
                                        )
                            )
                        }
                    }
                }

                Text(
                    text = if (esAporte) {

                        "El dinero quedará reservado para esta meta. " +
                                "No se registrará como un gasto."

                    } else {

                        "El dinero volverá a tu saldo disponible. " +
                                "No se registrará como un ingreso."
                    },

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                estado.error?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.procesando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onConfirmar,

                enabled = !estado.procesando &&
                        !estado.cargando &&
                        estado.errorCarga == null &&
                        montoValido
            ) {

                Text(
                    if (esAporte) {
                        "Agregar"
                    } else {
                        "Retirar"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancelar,
                enabled = !estado.procesando
            ) {

                Text("Cancelar")
            }
        }
    )
}

// ==========================================
// CALENDARIO PARA FECHA OBJETIVO
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarioMeta(
    fechaSeleccionada: LocalDate?,
    onSeleccionar: (LocalDate) -> Unit,
    onCancelar: () -> Unit
) {

    val hoy = LocalDate.now()

    val fechaInicial = fechaSeleccionada
        ?.takeUnless { it.isBefore(hoy) }
        ?: hoy

    val hoyMillis = hoy
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val fechasPermitidas = remember(hoyMillis) {

        object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {

                return utcTimeMillis >= hoyMillis
            }

            override fun isSelectableYear(
                year: Int
            ): Boolean {

                return year >= hoy.year
            }
        }
    }

    val datePickerState = rememberDatePickerState(

        initialSelectedDateMillis = fechaInicial
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli(),

        yearRange = hoy.year..maxOf(
            hoy.year + 100,
            fechaInicial.year
        ),

        selectableDates = fechasPermitidas
    )

    DatePickerDialog(

        onDismissRequest = onCancelar,

        confirmButton = {

            TextButton(
                enabled = datePickerState.selectedDateMillis
                    ?.let { it >= hoyMillis } == true,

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

            TextButton(onClick = onCancelar) {

                Text("Cancelar")
            }
        }
    ) {

        DatePicker(
            state = datePickerState
        )
    }
}