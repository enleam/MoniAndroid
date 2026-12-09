package com.enleam.moni.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Encabezado principal de una pantalla
@Composable
fun MoniHeader(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        if (onVolver != null) {

            TextButton(onClick = onVolver) {
                Text("← Volver")
            }
        }

        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        subtitulo?.let {

            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Encabezado de una seccion con accion opcional
@Composable
fun MoniSectionHeader(
    titulo: String,
    textoAccion: String? = null,
    onAccion: (() -> Unit)? = null
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        if (textoAccion != null && onAccion != null) {

            TextButton(onClick = onAccion) {
                Text(textoAccion)
            }
        }
    }
}

// Componente para mostrar listas vacias
@Composable
fun MoniEmptyState(
    titulo: String,
    descripcion: String,
    simbolo: String = "—",
    textoAccion: String? = null,
    onAccion: (() -> Unit)? = null
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Surface(
                modifier = Modifier.size(60.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = simbolo,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (textoAccion != null && onAccion != null) {

                Button(onClick = onAccion) {
                    Text(textoAccion)
                }
            }
        }
    }
}

// Indicador de carga reutilizable
@Composable
fun MoniLoading(
    mensaje: String = "Cargando información..."
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            CircularProgressIndicator()

            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Boton principal de la aplicacion
@Composable
fun MoniActionButton(
    texto: String,
    habilitado: Boolean = true,
    procesando: Boolean = false,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        enabled = habilitado && !procesando,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {

        if (procesando) {

            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        } else {

            Text(texto)
        }
    }
}

// Dialogo de confirmacion reutilizable
@Composable
fun MoniConfirmDialog(
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Confirmar",
    textoCancelar: String = "Cancelar",
    accionPeligrosa: Boolean = false,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onCancelar,

        title = {
            Text(titulo)
        },

        text = {
            Text(mensaje)
        },

        confirmButton = {

            TextButton(
                onClick = onConfirmar,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (accionPeligrosa) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            ) {

                Text(textoConfirmar)
            }
        },

        dismissButton = {

            TextButton(onClick = onCancelar) {
                Text(textoCancelar)
            }
        }
    )
}