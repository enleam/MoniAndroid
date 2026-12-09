package com.enleam.moni.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.enleam.moni.data.local.database.MoniDatabase
import com.enleam.moni.data.repository.BackupRestauracionRepository
import com.enleam.moni.data.repository.CopiaRestaurable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.security.GeneralSecurityException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun RestaurarBackupControl(

    usuarioId: Long,

    habilitado: Boolean = true,

    onOcupadoChange: (Boolean) -> Unit = {}

) {

    val context =
        LocalContext.current.applicationContext

    val scope = rememberCoroutineScope()

    val repository = remember(context) {

        BackupRestauracionRepository(

            MoniDatabase.getInstance(context)
        )
    }

    var uriSeleccionada by remember(usuarioId) {

        mutableStateOf<Uri?>(null)
    }

    var copiaPreparada by remember(usuarioId) {

        mutableStateOf<CopiaRestaurable?>(null)
    }

    var seleccionando by remember {

        mutableStateOf(false)
    }

    var procesando by remember {

        mutableStateOf(false)
    }

    var mensajeProceso by remember {

        mutableStateOf("")
    }

    var mensaje by remember {

        mutableStateOf<String?>(null)
    }

    var esError by remember {

        mutableStateOf(false)
    }

    // ==========================================
    // SELECTOR DE ARCHIVOS LOCALES
    // ==========================================

    val contratoArchivo = remember {

        object : ActivityResultContracts.OpenDocument() {

            override fun createIntent(

                context: Context,

                input: Array<String>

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

            contract = contratoArchivo

        ) { uri ->

            seleccionando = false

            if (uri != null) {

                uriSeleccionada = uri

                mensaje = null

            } else {

                mensaje = "Restauración cancelada"

                esError = false
            }
        }

    val ocupado =
        seleccionando ||
                procesando ||
                uriSeleccionada != null ||
                copiaPreparada != null

    val actualizarOcupado by rememberUpdatedState(
        onOcupadoChange
    )

    LaunchedEffect(ocupado) {

        actualizarOcupado(ocupado)
    }

    DisposableEffect(Unit) {

        onDispose {

            actualizarOcupado(false)
        }
    }

    // ==========================================
    // BOTON PRINCIPAL
    // ==========================================

    OutlinedButton(

        onClick = {

            mensaje = null

            seleccionando = true

            try {

                selectorArchivo.launch(
                    arrayOf("*/*")
                )

            } catch (e: Exception) {

                seleccionando = false

                mensaje =
                    "No se pudo abrir el explorador de archivos"

                esError = true
            }
        },

        enabled = habilitado && !ocupado,

        modifier = Modifier.fillMaxWidth()

    ) {

        Text("Restaurar copia de seguridad")
    }

    Text(

        text = "Recupera tus registros desde un archivo .moni. " +
                "Tu usuario y contraseña actuales se conservarán.",

        style = MaterialTheme.typography.bodySmall
    )

    mensaje?.let { texto ->

        HorizontalDivider()

        Text(

            text = texto,

            color = if (esError) {

                MaterialTheme.colorScheme.error

            } else {

                MaterialTheme.colorScheme.onPrimaryContainer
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

    // ==========================================
    // SOLICITAR CONTRASENA
    // ==========================================

    val archivo = uriSeleccionada

    if (archivo != null) {

        ContrasenaRestauracionDialog(

            onCancelar = {

                uriSeleccionada = null

                mensaje = "Restauración cancelada"

                esError = false
            },

            onConfirmar = { clave ->

                uriSeleccionada = null

                procesando = true

                mensajeProceso =
                    "Validando copia de seguridad..."

                scope.launch {

                    try {

                        copiaPreparada =
                            repository.prepararRestauracion(

                                context = context,

                                uri = archivo,

                                contrasena = clave,

                                usuarioId = usuarioId
                            )

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: GeneralSecurityException) {

                        mensaje =
                            "Contraseña incorrecta o archivo dañado."

                        esError = true

                    } catch (e: IllegalArgumentException) {

                        mensaje = e.message
                            ?: "La copia no es compatible."

                        esError = true

                    } catch (e: Exception) {

                        mensaje =
                            "No se pudo leer o validar la copia."

                        esError = true

                    } finally {

                        clave.fill('\u0000')

                        procesando = false
                    }
                }
            }
        )
    }

    // ==========================================
    // MOSTRAR VISTA PREVIA
    // ==========================================

    val copia = copiaPreparada

    if (copia != null) {

        ConfirmarRestauracionDialog(

            copia = copia,

            onCancelar = {

                copiaPreparada = null

                mensaje = "Restauración cancelada"

                esError = false
            },

            onRestaurar = {

                copiaPreparada = null

                procesando = true

                mensajeProceso =
                    "Restaurando tus datos financieros..."

                scope.launch {

                    try {

                        val cantidad =
                            repository.restaurar(

                                usuarioId = usuarioId,

                                copia = copia
                            )

                        mensaje =
                            "Copia restaurada correctamente. " +
                                    "$cantidad registros recuperados."

                        esError = false

                    } catch (e: CancellationException) {

                        throw e

                    } catch (e: Exception) {

                        mensaje =
                            "No se pudo completar la restauración. " +
                                    "Consulta tus registros antes de reintentar."

                        esError = true

                    } finally {

                        procesando = false
                    }
                }
            }
        )
    }

    // ==========================================
    // INDICADOR DE PROCESAMIENTO
    // ==========================================

    if (procesando) {

        AlertDialog(

            onDismissRequest = {},

            title = {

                Text("Copias de seguridad")
            },

            text = {

                Column(

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(16.dp),

                    modifier = Modifier.fillMaxWidth()

                ) {

                    CircularProgressIndicator()

                    Text(mensajeProceso)

                    Text(

                        text = "No cierres la aplicación.",

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }
            },

            confirmButton = {}
        )
    }
}

// ==========================================
// FORMULARIO DE CONTRASENA
// ==========================================

@Composable
private fun ContrasenaRestauracionDialog(

    onCancelar: () -> Unit,

    onConfirmar: (CharArray) -> Unit

) {

    var contrasena by remember {

        mutableStateOf("")
    }

    var mostrarContrasena by remember {

        mutableStateOf(false)
    }

    val contrasenaValida =
        contrasena.length in 12..128 &&
                contrasena.isNotBlank()

    AlertDialog(

        onDismissRequest = onCancelar,

        title = {

            Text("Desbloquear copia de seguridad")
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Text(

                    text = "Introduce la contraseña que utilizaste " +
                            "al exportar esta copia."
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

                Text(

                    text = "Todavía no se modificarán tus datos.",

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }
        },

        confirmButton = {

            TextButton(

                enabled = contrasenaValida,

                onClick = {

                    val clave =
                        contrasena.toCharArray()

                    contrasena = ""

                    onConfirmar(clave)
                }

            ) {

                Text("Validar copia")
            }
        },

        dismissButton = {

            TextButton(

                onClick = {

                    contrasena = ""

                    onCancelar()
                }

            ) {

                Text("Cancelar")
            }
        }
    )
}

// ==========================================
// CONFIRMACION DE RESTAURACION
// ==========================================

@Composable
private fun ConfirmarRestauracionDialog(

    copia: CopiaRestaurable,

    onCancelar: () -> Unit,

    onRestaurar: () -> Unit

) {

    var aceptaReemplazo by remember(copia) {

        mutableStateOf(false)
    }

    val fecha = remember(copia) {

        Instant.parse(
            copia.fechaExportacion
        ).atZone(

            ZoneId.systemDefault()

        ).format(

            DateTimeFormatter.ofPattern(
                "dd/MM/yyyy HH:mm"
            )
        )
    }

    val nombres = mapOf(

        "categorias" to "Categorías",

        "movimientos" to "Movimientos",

        "presupuestos" to "Presupuestos",

        "metas_ahorro" to "Metas de ahorro"
    )

    AlertDialog(

        onDismissRequest = onCancelar,

        title = {

            Text("Copia validada")
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                Text(

                    text = "Fecha de exportación: $fecha",

                    style =
                        MaterialTheme.typography.bodySmall
                )

                HorizontalDivider()

                copia.cantidades.forEach {
                        (tabla, cantidad) ->

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text = nombres[tabla] ?: tabla,

                            modifier = Modifier.weight(1f)
                        )

                        Text(

                            text = cantidad.toString(),

                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider()

                Text(

                    text = "Total: ${copia.totalRegistros} registros",

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = "Los registros financieros actuales " +
                            "serán reemplazados. Te recomendamos " +
                            "exportar una copia de ellos antes de continuar.",

                    color = MaterialTheme.colorScheme.error,

                    style =
                        MaterialTheme.typography.bodyMedium
                )

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Checkbox(

                        checked = aceptaReemplazo,

                        onCheckedChange = {

                            aceptaReemplazo = it
                        }
                    )

                    Text(

                        text = "Acepto reemplazar mis datos actuales.",

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                enabled = aceptaReemplazo,

                onClick = onRestaurar

            ) {

                Text("Restaurar datos")
            }
        },

        dismissButton = {

            TextButton(

                onClick = onCancelar

            ) {

                Text("Cancelar")
            }
        }
    )
}