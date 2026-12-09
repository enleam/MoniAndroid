package com.enleam.moni.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.ui.components.AuthFeedback
import com.enleam.moni.ui.components.MoniHeader
import com.enleam.moni.ui.components.MoniConfirmDialog
import com.enleam.moni.ui.components.MoniSectionHeader
import com.enleam.moni.viewmodel.AuthUiState

@Composable
fun PerfilScreen(
    estado: AuthUiState,
    onCambiarPassword: () -> Unit,
    onCerrarSesion: () -> Unit,
    onVolver: () -> Unit
) {

    val usuario = estado.usuario ?: return

    var mostrarConfirmacion by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        MoniHeader(
            titulo = "Mi perfil",
            subtitulo = "Administra tu cuenta de Moni",
            onVolver = {
                if (!estado.procesando) {
                    onVolver()
                }
            }
        )

        // Tarjeta de informacion del usuario
        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            ),

            shape = MaterialTheme.shapes.extraLarge
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Surface(
                    modifier = Modifier.size(80.dp),

                    shape = MaterialTheme.shapes.extraLarge,

                    color = MaterialTheme.colorScheme.primary
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = usuario.nombre
                                .take(1)
                                .uppercase(),

                            style = MaterialTheme.typography
                                .displaySmall,

                            color = MaterialTheme.colorScheme
                                .onPrimary,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = usuario.nombre,

                    style = MaterialTheme.typography
                        .headlineSmall,

                    color = MaterialTheme.colorScheme
                        .onPrimaryContainer,

                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Cuenta local de Moni",

                    style = MaterialTheme.typography.bodyMedium,

                    color = MaterialTheme.colorScheme
                        .onPrimaryContainer
                )
            }
        }

        // Seguridad
        MoniSectionHeader(
            titulo = "Seguridad"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Contraseña de acceso",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Puedes actualizar tu contraseña en cualquier momento.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                OutlinedButton(
                    onClick = onCambiarPassword,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !estado.procesando
                ) {

                    Text("Cambiar contraseña")
                }
            }
        }

        AuthFeedback(estado)

        // Privacidad
        MoniSectionHeader(
            titulo = "Privacidad"
        )

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Almacenamiento local",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Tu información permanece en este dispositivo.",

                    style = MaterialTheme.typography.bodyMedium,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                HorizontalDivider()

                Text(
                    text = "No se requiere correo electrónico.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Funciona sin conexión a Internet.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Sin sincronización en la nube.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        OutlinedButton(
            onClick = {
                mostrarConfirmacion = true
            },

            modifier = Modifier.fillMaxWidth(),

            enabled = !estado.procesando,

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {

            Text("Cerrar sesión")
        }

        if (estado.procesando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = "Moni · Versión 1.0",

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }

    // Confirmacion antes de cerrar sesion
    if (mostrarConfirmacion) {

        MoniConfirmDialog(
            titulo = "Cerrar sesión",

            mensaje = "¿Estás seguro de que deseas cerrar sesión? " +
                    "Tus datos permanecerán guardados en este dispositivo.",

            textoConfirmar = "Cerrar sesión",

            accionPeligrosa = true,

            onConfirmar = {

                mostrarConfirmacion = false

                onCerrarSesion()
            },

            onCancelar = {

                mostrarConfirmacion = false
            }
        )
    }
}