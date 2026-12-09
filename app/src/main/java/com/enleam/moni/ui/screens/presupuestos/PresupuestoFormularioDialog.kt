package com.enleam.moni.ui.screens.presupuestos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.PresupuestoProgreso
import com.enleam.moni.ui.components.IndicadorProgresoPresupuesto
import com.enleam.moni.ui.components.formatearPeriodoPresupuesto
import com.enleam.moni.viewmodel.PresupuestosUiState

@Composable
fun PresupuestoFormularioDialog(
    estado: PresupuestosUiState,
    onCategoriaChange: (Long) -> Unit,
    onMontoChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {

    val formulario = estado.formulario ?: return

    var expandido by remember {
        mutableStateOf(false)
    }

    val montoCentimos =
        formulario.obtenerMontoCentimos()

    AlertDialog(

        onDismissRequest = {

            if (!estado.procesando) {
                onCancelar()
            }
        },

        title = {

            Text(
                if (formulario.esEdicion) {
                    "Editar presupuesto"
                } else {
                    "Nuevo presupuesto"
                }
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                // Periodo seleccionado
                Text(
                    text = "Periodo",

                    style = MaterialTheme.typography
                        .titleSmall
                )

                Text(
                    text = formatearPeriodoPresupuesto(
                        formulario.periodo
                    ),

                    style = MaterialTheme.typography
                        .titleMedium,

                    color = MaterialTheme.colorScheme.primary
                )

                // Categoria
                Text(
                    text = "Categoría de gasto",

                    style = MaterialTheme.typography.titleSmall
                )

                if (formulario.esEdicion) {

                    Text(
                        text = formulario.nombreCategoria,

                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "La categoría y el periodo no se pueden modificar.",

                        style = MaterialTheme.typography.bodySmall,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )

                } else {

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        OutlinedButton(
                            onClick = {
                                expandido = true
                            },

                            enabled = !estado.procesando &&
                                    estado.categoriasDisponibles.isNotEmpty(),

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = formulario.nombreCategoria
                                    .ifBlank {
                                        "Seleccionar categoría"
                                    },

                                modifier = Modifier.weight(1f)
                            )

                            Text("▾")
                        }

                        DropdownMenu(
                            expanded = expandido &&
                                    !estado.procesando,

                            onDismissRequest = {
                                expandido = false
                            },

                            modifier = Modifier.heightIn(
                                max = 280.dp
                            )
                        ) {

                            estado.categoriasDisponibles
                                .forEach { categoria ->

                                    DropdownMenuItem(
                                        text = {

                                            Text(categoria.nombre)
                                        },

                                        onClick = {

                                            onCategoriaChange(
                                                categoria.categoriaId
                                            )

                                            expandido = false
                                        }
                                    )
                                }
                        }
                    }

                    if (
                        estado.categoriasDisponibles.isEmpty()
                    ) {

                        Text(
                            text = "No hay categorías disponibles.",

                            color = MaterialTheme.colorScheme.error,

                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Monto del presupuesto
                OutlinedTextField(
                    value = formulario.monto,

                    onValueChange = onMontoChange,

                    label = {
                        Text("Límite mensual")
                    },

                    prefix = {
                        Text("S/ ")
                    },

                    placeholder = {
                        Text("0.00")
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    textStyle = MaterialTheme.typography
                        .headlineSmall,

                    singleLine = true,

                    enabled = !estado.procesando,

                    modifier = Modifier.fillMaxWidth()
                )

                // Vista previa del consumo real
                if (
                    formulario.categoriaId != null &&
                    montoCentimos != null &&
                    !estado.cargando &&
                    estado.errorCarga == null
                ) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surface
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = "Resumen estimado",

                                style = MaterialTheme.typography
                                    .titleSmall
                            )

                            IndicadorProgresoPresupuesto(

                                progreso = PresupuestoProgreso(

                                    limiteCentimos =
                                        montoCentimos,

                                    gastadoCentimos =
                                        estado.gastadoFormularioCentimos
                                )
                            )
                        }
                    }
                }

                Text(
                    text = "El presupuesto es un límite informativo. " +
                            "No se descontará de tu saldo disponible.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                estado.error?.let { error ->

                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,

                        style = MaterialTheme.typography.bodySmall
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
                        formulario.categoriaId != null &&
                        formulario.monto.isNotBlank()
            ) {

                Text(
                    if (formulario.esEdicion) {
                        "Guardar cambios"
                    } else {
                        "Crear presupuesto"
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