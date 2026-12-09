package com.enleam.moni.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.enleam.moni.ui.components.AuthButton
import com.enleam.moni.ui.components.AuthFeedback
import com.enleam.moni.ui.components.AuthPage
import com.enleam.moni.ui.components.AuthPasswordField
import com.enleam.moni.viewmodel.AuthUiState

@Composable
fun RegistroScreen(
    estado: AuthUiState,
    onRegistro: (String, String, String) -> Unit,
    onRegistroExitoso: () -> Unit,
    onVolver: () -> Unit
) {

    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmarPassword by remember {
        mutableStateOf("")
    }

    // Volver al login cuando se complete el registro
    LaunchedEffect(estado.registroExitoso) {

        if (estado.registroExitoso) {

            password = ""

            confirmarPassword = ""

            onRegistroExitoso()
        }
    }

    BackHandler {

        if (!estado.procesando) {

            onVolver()
        }
    }

    AuthPage(
        titulo = "Crea tu cuenta",
        subtitulo = "Comienza a organizar tus finanzas personales"
    ) {

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
            },
            label = {
                Text("Nombre de usuario")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !estado.procesando
        )

        AuthPasswordField(
            valor = password,
            onValorChange = {
                password = it
            },
            etiqueta = "Contraseña",
            habilitado = !estado.procesando
        )

        AuthPasswordField(
            valor = confirmarPassword,
            onValorChange = {
                confirmarPassword = it
            },
            etiqueta = "Confirmar contraseña",
            habilitado = !estado.procesando
        )

        Text(
            text = "La contraseña debe tener al menos 8 caracteres.",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (
            confirmarPassword.isNotEmpty() &&
            password != confirmarPassword
        ) {

            Text(
                text = "Las contraseñas no coinciden",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall
            )
        }

        AuthFeedback(estado)

        AuthButton(
            texto = "Crear cuenta",
            procesando = estado.procesando,
            habilitado = nombre.isNotBlank() &&
                    password.isNotBlank() &&
                    confirmarPassword.isNotBlank(),
            onClick = {

                onRegistro(
                    nombre,
                    password,
                    confirmarPassword
                )
            }
        )

        TextButton(
            onClick = onVolver,
            enabled = !estado.procesando
        ) {

            Text("Volver al inicio de sesión")
        }

        HorizontalDivider()

        Text(
            text = "No necesitas correo electrónico ni conexión a Internet.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}