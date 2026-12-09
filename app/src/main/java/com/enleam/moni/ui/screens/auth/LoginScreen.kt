package com.enleam.moni.ui.screens.auth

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

import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle

import androidx.compose.ui.text.font.FontWeight

@Composable
fun LoginScreen(
    estado: AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegistro: () -> Unit
) {

    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    AuthPage(
        titulo = "Bienvenido de nuevo",
        subtitulo = "Inicia sesión para gestionar tus finanzas"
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

        AuthFeedback(estado)

        AuthButton(
            texto = "Iniciar sesión",
            procesando = estado.procesando,
            habilitado = nombre.isNotBlank() &&
                    password.isNotBlank(),
            onClick = {

                onLogin(
                    nombre,
                    password
                )
            }
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Text("¿Todavía no tienes una cuenta?")

        OutlinedButton(
            onClick = onRegistro,
            modifier = Modifier.fillMaxWidth(),
            enabled = !estado.procesando
        ) {

            Text("Crear cuenta")
        }

        // Firma del desarrollador
        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(

            text = buildAnnotatedString {

                append("desarrollado por ")

                withStyle(
                    style = SpanStyle(

                        color = MaterialTheme.colorScheme.primary,

                        fontWeight = FontWeight.SemiBold
                    )
                ) {

                    append("enleam")
                }
            },

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant,

            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),

            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Tus datos se almacenan en este dispositivo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}