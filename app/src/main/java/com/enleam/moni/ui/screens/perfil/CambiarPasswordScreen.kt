package com.enleam.moni.ui.screens.perfil

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.enleam.moni.ui.components.AuthButton
import com.enleam.moni.ui.components.AuthFeedback
import com.enleam.moni.ui.components.AuthPage
import com.enleam.moni.ui.components.AuthPasswordField
import com.enleam.moni.viewmodel.AuthUiState

@Composable
fun CambiarPasswordScreen(
    estado: AuthUiState,
    onCambiarPassword: (String, String, String) -> Unit,
    onVolver: () -> Unit
) {

    var passwordActual by remember {
        mutableStateOf("")
    }

    var passwordNueva by remember {
        mutableStateOf("")
    }

    var confirmarPassword by remember {
        mutableStateOf("")
    }

    // Limpiar los campos despues de actualizar la contraseña
    LaunchedEffect(estado.mensaje) {

        if (
            estado.mensaje ==
            "Contraseña actualizada correctamente"
        ) {

            passwordActual = ""

            passwordNueva = ""

            confirmarPassword = ""
        }
    }

    BackHandler {

        if (!estado.procesando) {

            onVolver()
        }
    }

    AuthPage(
        titulo = "Cambiar contraseña",
        subtitulo = "Actualiza la seguridad de tu cuenta"
    ) {

        AuthPasswordField(
            valor = passwordActual,
            onValorChange = {
                passwordActual = it
            },
            etiqueta = "Contraseña actual",
            habilitado = !estado.procesando
        )

        AuthPasswordField(
            valor = passwordNueva,
            onValorChange = {
                passwordNueva = it
            },
            etiqueta = "Nueva contraseña",
            habilitado = !estado.procesando
        )

        AuthPasswordField(
            valor = confirmarPassword,
            onValorChange = {
                confirmarPassword = it
            },
            etiqueta = "Confirmar nueva contraseña",
            habilitado = !estado.procesando
        )

        Text(
            text = "Utiliza una contraseña de al menos 8 caracteres.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (
            confirmarPassword.isNotEmpty() &&
            passwordNueva != confirmarPassword
        ) {

            Text(
                text = "Las contraseñas nuevas no coinciden",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        AuthFeedback(estado)

        AuthButton(
            texto = "Guardar cambios",
            procesando = estado.procesando,
            habilitado = passwordActual.isNotBlank() &&
                    passwordNueva.isNotBlank() &&
                    confirmarPassword.isNotBlank(),
            onClick = {

                onCambiarPassword(
                    passwordActual,
                    passwordNueva,
                    confirmarPassword
                )
            }
        )

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            enabled = !estado.procesando
        ) {

            Text("Volver")
        }
    }
}