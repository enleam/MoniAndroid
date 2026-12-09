package com.enleam.moni.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.BackupRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

import android.content.Context
import android.content.Intent

@Composable
fun TarjetaBackup(
    usuarioId: Long
) {

    val context =
        LocalContext.current.applicationContext

    val scope = rememberCoroutineScope()

    val repository = remember(context) {

        BackupRepository(

            MoniDatabase.getInstance(
                context
            )
        )
    }

    var mostrarFormulario by remember {

        mutableStateOf(false)
    }

    var procesando by remember {

        mutableStateOf(false)
    }

    var restauracionEnCurso by remember {

        mutableStateOf(false)
    }

    var copiaPendiente by remember {

        mutableStateOf<ByteArray?>(null)
    }

    var mensaje by remember {

        mutableStateOf<String?>(null)
    }

    var esError by remember {

        mutableStateOf(false)
    }

    // ==========================================
    // SELECTOR DE UBICACION DEL ARCHIVO
    // ==========================================

    val contratoExportacion = remember {

        object : ActivityResultContracts.CreateDocument(
            "application/octet-stream"
        ) {

            override fun createIntent(
                context: Context,
                input: String
            ): Intent {

                return super.createIntent(
                    context,
                    input
                ).putExtra(
                    Intent.EXTRA_LOCAL_ONLY,
                    true
                )
            }
        }
    }

    val selectorArchivo =
        rememberLauncherForActivityResult(

            contract = contratoExportacion

        ) { uri ->

            val contenido = copiaPendiente

            copiaPendiente = null

            when {

                uri == null -> {

                    mensaje = "Exportación cancelada"

                    esError = false
                }

                contenido == null -> {

                    mensaje = "No se pudo recuperar la copia. " +
                            "Inténtalo nuevamente."

                    esError = true
                }

                else -> {

                    procesando = true

                    scope.launch {

                        try {

                            repository.guardarArchivo(

                                context = context,

                                uri = uri,

                                contenido = contenido
                            )

                            mensaje =
                                "Copia de seguridad guardada correctamente"

                            esError = false

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            mensaje =
                                "No se pudo guardar la copia. " +
                                        "Revisa la ubicación seleccionada."

                            esError = true

                        } finally {

                            procesando = false
                        }
                    }
                }
            }
        }

    val ocupado =
        procesando ||
                copiaPendiente != null ||
                restauracionEnCurso

    // ==========================================
    // TARJETA PRINCIPAL
    // ==========================================

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.large,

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

                text = "Protege tus finanzas",

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold
            )

            Text(

                text = "Guarda una copia cifrada de tus " +
                        "registros financieros para recuperarlos " +
                        "cuando cambies de celular.",

                style = MaterialTheme.typography.bodyMedium
            )

            HorizontalDivider(

                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            listOf(

                "Movimientos e historial",

                "Categorías",

                "Presupuestos",

                "Metas de ahorro"

            ).forEach { informacion ->

                Text(

                    text = "✓ $informacion",

                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(

                onClick = {

                    mensaje = null

                    mostrarFormulario = true
                },

                enabled = !ocupado,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Exportar copia de seguridad")
            }

            RestaurarBackupControl(

                usuarioId = usuarioId,

                habilitado =
                    !procesando && copiaPendiente == null,

                onOcupadoChange = { ocupadoRestauracion ->

                    restauracionEnCurso =
                        ocupadoRestauracion
                }
            )

            if (procesando) {

                LinearProgressIndicator(

                    modifier = Modifier.fillMaxWidth()
                )

                Text(

                    text = "Procesando copia de seguridad...",

                    style = MaterialTheme.typography.bodySmall
                )
            }

            mensaje?.let { texto ->

                HorizontalDivider()

                Text(

                    text = texto,

                    color = if (esError) {

                        MaterialTheme.colorScheme.error

                    } else {

                        MaterialTheme.colorScheme
                            .onPrimaryContainer
                    },

                    fontWeight = FontWeight.SemiBold
                )

                TextButton(

                    onClick = {

                        mensaje = null
                    }
                ) {

                    Text("Cerrar")
                }
            }
        }
    }

    // ==========================================
    // GENERAR COPIA DESDE EL FORMULARIO
    // ==========================================

    if (mostrarFormulario) {

        ContrasenaBackupDialog(

            onCancelar = {

                mostrarFormulario = false
            },

            onConfirmar = { clave ->

                mostrarFormulario = false

                procesando = true

                mensaje = null

                scope.launch {

                    try {

                        val copia =
                            repository.generarCopia(

                                usuarioId = usuarioId,

                                contrasena = clave
                            )

                        copiaPendiente = copia

                        val fecha = LocalDateTime.now()
                            .format(

                                DateTimeFormatter.ofPattern(
                                    "yyyy-MM-dd_HH-mm-ss"
                                )
                            )

                        selectorArchivo.launch(
                            "Moni_$fecha.moni"
                        )

                    } catch (e: CancellationException) {

                        copiaPendiente = null

                        throw e

                    } catch (e: Exception) {

                        copiaPendiente = null

                        mensaje =
                            "No se pudo generar la copia de seguridad."

                        esError = true

                    } finally {

                        clave.fill('\u0000')

                        procesando = false
                    }
                }
            }
        )
    }
}

// ==========================================
// FORMULARIO DE CONTRASENA PARA LA COPIA
// ==========================================

@Composable
private fun ContrasenaBackupDialog(

    onCancelar: () -> Unit,

    onConfirmar: (CharArray) -> Unit

) {

    var contrasena by remember {

        mutableStateOf("")
    }

    var confirmacion by remember {

        mutableStateOf("")
    }

    var mostrarContrasena by remember {

        mutableStateOf(false)
    }

    val longitudValida =
        contrasena.length in 12..128 &&
                contrasena.isNotBlank()

    val coinciden =
        contrasena == confirmacion

    AlertDialog(

        onDismissRequest = onCancelar,

        title = {

            Text("Proteger copia de seguridad")
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(

                    text = "Crea una contraseña para proteger " +
                            "el archivo. Utiliza una frase larga " +
                            "que puedas recordar."
                )

                OutlinedTextField(

                    value = contrasena,

                    onValueChange = {

                        if (it.length <= 128) {

                            contrasena = it
                        }
                    },

                    label = {

                        Text("Contraseña de la copia")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    keyboardOptions = KeyboardOptions(

                        keyboardType = KeyboardType.Password
                    ),

                    visualTransformation =
                        if (mostrarContrasena) {

                            VisualTransformation.None

                        } else {

                            PasswordVisualTransformation()
                        },

                    supportingText = {

                        Text("Mínimo 12 caracteres")
                    },

                    trailingIcon = {

                        TextButton(

                            onClick = {

                                mostrarContrasena =
                                    !mostrarContrasena
                            }
                        ) {

                            Text(

                                if (mostrarContrasena) {

                                    "Ocultar"

                                } else {

                                    "Ver"
                                }
                            )
                        }
                    }
                )

                OutlinedTextField(

                    value = confirmacion,

                    onValueChange = {

                        if (it.length <= 128) {

                            confirmacion = it
                        }
                    },

                    label = {

                        Text("Confirmar contraseña")
                    },

                    modifier = Modifier.fillMaxWidth(),

                    singleLine = true,

                    keyboardOptions = KeyboardOptions(

                        keyboardType = KeyboardType.Password
                    ),

                    visualTransformation =
                        if (mostrarContrasena) {

                            VisualTransformation.None

                        } else {

                            PasswordVisualTransformation()
                        },

                    isError =
                        confirmacion.isNotEmpty() &&
                                !coinciden
                )

                if (
                    confirmacion.isNotEmpty() &&
                    !coinciden
                ) {

                    Text(

                        text = "Las contraseñas no coinciden",

                        color = MaterialTheme.colorScheme.error,

                        style = MaterialTheme.typography.bodySmall
                    )
                }

                HorizontalDivider()

                Text(

                    text = "Si olvidas esta contraseña, " +
                            "no podrás restaurar la copia.",

                    color = MaterialTheme.colorScheme.error,

                    style = MaterialTheme.typography.bodySmall
                )
            }
        },

        confirmButton = {

            TextButton(

                enabled = longitudValida && coinciden,

                onClick = {

                    val clave =
                        contrasena.toCharArray()

                    contrasena = ""

                    confirmacion = ""

                    onConfirmar(clave)
                }
            ) {

                Text("Continuar")
            }
        },

        dismissButton = {

            TextButton(

                onClick = {

                    contrasena = ""

                    confirmacion = ""

                    onCancelar()
                }
            ) {

                Text("Cancelar")
            }
        }
    )
}