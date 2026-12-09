package com.enleam.moni.ui.screens.categorias

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.CategoriaColorUtils
import com.enleam.moni.viewmodel.CategoriaFormularioEstado

@Composable
fun CategoriaFormularioDialog(
    formulario: CategoriaFormularioEstado,
    procesando: Boolean,
    error: String?,
    onNombreChange: (String) -> Unit,
    onTipoChange: (TipoMovimiento) -> Unit,
    onColorChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
    onDesactivar: (() -> Unit)? = null
) {

    AlertDialog(
        onDismissRequest = {

            if (!procesando) {
                onCancelar()
            }
        },

        title = {

            Text(
                if (formulario.esEdicion) {
                    "Editar categoría"
                } else {
                    "Nueva categoría"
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

                // Tipo de categoria
                Text(
                    text = "Tipo de categoría",
                    style = MaterialTheme.typography.titleSmall
                )

                if (formulario.esEdicion) {

                    Text(
                        text = if (
                            formulario.tipo ==
                            TipoMovimiento.INGRESO
                        ) {
                            "Ingreso"
                        } else {
                            "Gasto"
                        },
                        color =
                            MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "El tipo de una categoría existente no se puede modificar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )

                } else {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        TipoMovimiento.entries.forEach { tipo ->

                            FilterChip(
                                selected =
                                    formulario.tipo == tipo,

                                onClick = {
                                    onTipoChange(tipo)
                                },

                                enabled = !procesando,

                                modifier = Modifier.weight(1f),

                                label = {

                                    Text(
                                        if (
                                            tipo ==
                                            TipoMovimiento.INGRESO
                                        ) {
                                            "Ingreso"
                                        } else {
                                            "Gasto"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

                // Nombre
                OutlinedTextField(
                    value = formulario.nombre,
                    onValueChange = onNombreChange,
                    label = {
                        Text("Nombre")
                    },
                    placeholder = {
                        Text("Ej. Movilidad")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !procesando,
                    singleLine = true,
                    supportingText = {

                        Text(
                            "${formulario.nombre.length}/50"
                        )
                    }
                )

                // Selector de colores
                Text(
                    text = "Color de la categoría",
                    style = MaterialTheme.typography.titleSmall
                )

                SelectorColoresCategoria(
                    colorSeleccionado = formulario.color,
                    habilitado = !procesando,
                    onSeleccionar = onColorChange
                )

                // Vista previa
                Text(
                    text = "Vista previa",
                    style = MaterialTheme.typography.labelMedium
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = CategoriaColorUtils
                                        .obtenerColor(
                                            formulario.color
                                        ),
                                    shape = CircleShape
                                )
                        )

                        Column {

                            Text(
                                text = formulario.nombre
                                    .ifBlank {
                                        "Nombre de categoría"
                                    },

                                style = MaterialTheme.typography
                                    .titleMedium
                            )

                            Text(
                                text = if (
                                    formulario.tipo ==
                                    TipoMovimiento.INGRESO
                                ) {
                                    "Ingreso"
                                } else {
                                    "Gasto"
                                },

                                style = MaterialTheme.typography
                                    .bodySmall,

                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            )
                        }
                    }
                }

                // Mostrar errores
                error?.let {

                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (procesando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Desactivar categoria
                if (
                    formulario.esEdicion &&
                    onDesactivar != null
                ) {

                    OutlinedButton(
                        onClick = onDesactivar,

                        enabled = !procesando,

                        modifier = Modifier.fillMaxWidth(),

                        colors = ButtonDefaults
                            .outlinedButtonColors(
                                contentColor =
                                    MaterialTheme.colorScheme.error
                            )
                    ) {

                        Text("Desactivar categoría")
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onGuardar,

                enabled = !procesando &&
                        formulario.nombre.isNotBlank()
            ) {

                Text(
                    if (formulario.esEdicion) {
                        "Guardar cambios"
                    } else {
                        "Crear categoría"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancelar,
                enabled = !procesando
            ) {

                Text("Cancelar")
            }
        }
    )
}

// ==========================================
// SELECTOR DE COLORES
// ==========================================

@Composable
private fun SelectorColoresCategoria(
    colorSeleccionado: String,
    habilitado: Boolean,
    onSeleccionar: (String) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        CategoriaColorUtils.coloresDisponibles
            .chunked(4)
            .forEach { fila ->

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceEvenly
                ) {

                    fila.forEach { codigo ->

                        val color = CategoriaColorUtils
                            .obtenerColor(codigo)

                        val seleccionado =
                            codigo.equals(
                                colorSeleccionado,
                                ignoreCase = true
                            )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .selectable(
                                    selected = seleccionado,
                                    enabled = habilitado,
                                    role = Role.RadioButton,
                                    onClick = {
                                        onSeleccionar(codigo)
                                    }
                                )
                                .semantics {
                                    contentDescription =
                                        "Color $codigo"
                                },

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color,
                                        CircleShape
                                    )
                                    .then(
                                        if (seleccionado) {

                                            Modifier.border(
                                                width = 2.dp,
                                                color = MaterialTheme
                                                    .colorScheme
                                                    .onSurface,
                                                shape = CircleShape
                                            )

                                        } else {

                                            Modifier
                                        }
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                if (seleccionado) {

                                    Text(
                                        text = "✓",

                                        color = if (
                                            color.luminance() > 0.5f
                                        ) {
                                            Color.Black
                                        } else {
                                            Color.White
                                        },

                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
    }
}