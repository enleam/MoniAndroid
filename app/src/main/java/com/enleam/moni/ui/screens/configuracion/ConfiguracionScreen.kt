package com.enleam.moni.ui.screens.configuracion

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.ConfiguracionMoni
import com.enleam.moni.domain.models.TemaMoni
import com.enleam.moni.ui.components.MoniHeader
import com.enleam.moni.ui.theme.LocalConfiguracionMoni

import com.enleam.moni.ui.components.TarjetaBackup

@Composable
fun ConfiguracionScreen(
    usuarioId: Long,
    onVolver: () -> Unit
) {

    val control = LocalConfiguracionMoni.current

    val configuracion = control.estado

    val context = LocalContext.current

    val version = remember(context) {

        obtenerVersion(context)
    }

    var confirmarRestablecer by rememberSaveable {

        mutableStateOf(false)
    }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // ==========================================
        // ENCABEZADO
        // ==========================================

        item {

            MoniHeader(

                titulo = "Configuración",

                subtitulo =
                    "Personaliza tu experiencia en Moni",

                onVolver = onVolver
            )
        }

        // ==========================================
        // APARIENCIA
        // ==========================================

        item {

            TituloConfiguracion(
                titulo = "Apariencia"
            )
        }

        item {

            TarjetaConfiguracion {

                Text(

                    text = "Tema de la aplicación",

                    style = MaterialTheme.typography.titleMedium,

                    fontWeight = FontWeight.SemiBold
                )

                Text(

                    text = "Elige cómo quieres visualizar Moni.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )

                Column(

                    modifier = Modifier.selectableGroup()

                ) {

                    TemaMoni.entries.forEach { tema ->

                        OpcionTema(

                            tema = tema,

                            seleccionado =
                                configuracion.tema == tema,

                            onSeleccionar = {

                                control.cambiarTema(tema)
                            }
                        )
                    }
                }
            }
        }

        // ==========================================
        // PREFERENCIAS
        // ==========================================

        item {

            TituloConfiguracion(
                titulo = "Preferencias"
            )
        }

        item {

            TarjetaConfiguracion {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(

                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(

                            text = "Moneda",

                            fontWeight = FontWeight.SemiBold
                        )

                        Text(

                            text = "Sol peruano (PEN)",

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }

                    Text(

                        text = "S/",

                        style = MaterialTheme.typography
                            .titleLarge,

                        color = MaterialTheme.colorScheme
                            .primary,

                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider()

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Column(

                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(

                            text = "Privacidad en Inicio",

                            fontWeight = FontWeight.SemiBold
                        )

                        Text(

                            text = "Ocultar saldos, ingresos, " +
                                    "gastos y movimientos recientes.",

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }

                    Switch(

                        checked =
                            configuracion.ocultarImportes,

                        onCheckedChange =
                            control.cambiarOcultarImportes
                    )
                }

                Text(

                    text = "Esta opción solo afecta la pantalla " +
                            "de Inicio. Tus datos seguirán disponibles " +
                            "en los demás módulos.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }
        }

        // ==========================================
        // COPIAS DE SEGURIDAD
        // ==========================================

        item {

            TituloConfiguracion(
                titulo = "Copias de seguridad"
            )
        }

        item {

            TarjetaBackup(
                usuarioId = usuarioId
            )
        }

        // ==========================================
        // INFORMACION DE LA APLICACION
        // ==========================================

        item {

            TituloConfiguracion(
                titulo = "Acerca de Moni"
            )
        }

        item {

            TarjetaConfiguracion {

                Text(

                    text = "Moni",

                    style = MaterialTheme.typography.headlineSmall,

                    color = MaterialTheme.colorScheme.primary,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = "Tus finanzas bajo control",

                    style = MaterialTheme.typography.bodyMedium
                )

                HorizontalDivider()

                FilaInformacionConfiguracion(

                    titulo = "Versión",

                    valor = version
                )

                HorizontalDivider()

                FilaInformacionConfiguracion(

                    titulo = "Almacenamiento",

                    valor = "Local"
                )

                HorizontalDivider()

                FilaInformacionConfiguracion(

                    titulo = "Conexión a Internet",

                    valor = "No requerida"
                )

                HorizontalDivider()

                Text(

                    text = "Moni almacena tus movimientos, " +
                            "categorías, presupuestos y metas de ahorro " +
                            "en tu dispositivo, sin utilizar servidores " +
                            "externos ni sincronización en la nube.",

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }
        }

        // ==========================================
        // RESTABLECER CONFIGURACION
        // ==========================================

        item {

            OutlinedButton(

                onClick = {

                    confirmarRestablecer = true
                },

                enabled =
                    configuracion != ConfiguracionMoni(),

                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Restablecer preferencias")
            }
        }

        item {

            Text(

                text = "Restablecer las preferencias no elimina " +
                        "tu cuenta ni tus registros financieros.",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme
                    .onSurfaceVariant
            )
        }

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }

    // Confirmacion para restablecer preferencias
    if (confirmarRestablecer) {

        AlertDialog(

            onDismissRequest = {

                confirmarRestablecer = false
            },

            title = {

                Text("Restablecer preferencias")
            },

            text = {

                Text(

                    "El tema volverá a seguir la configuración " +
                            "de Android y los importes de Inicio " +
                            "volverán a ser visibles. " +
                            "Tus registros financieros no se eliminarán."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        control.restablecerConfiguracion()

                        confirmarRestablecer = false
                    }
                ) {

                    Text("Restablecer")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        confirmarRestablecer = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

// ==========================================
// COMPONENTES AUXILIARES
// ==========================================

@Composable
private fun TituloConfiguracion(
    titulo: String
) {

    Text(

        text = titulo,

        style = MaterialTheme.typography.titleLarge,

        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun TarjetaConfiguracion(

    contenido: @Composable ColumnScope.() -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.large,

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp),

            content = contenido
        )
    }
}

@Composable
private fun OpcionTema(

    tema: TemaMoni,

    seleccionado: Boolean,

    onSeleccionar: () -> Unit

) {

    Row(

        modifier = Modifier

            .fillMaxWidth()

            .selectable(

                selected = seleccionado,

                onClick = onSeleccionar,

                role = Role.RadioButton
            )

            .padding(vertical = 12.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        RadioButton(

            selected = seleccionado,

            onClick = null
        )

        Column(

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(

                text = tema.etiqueta,

                fontWeight = if (seleccionado) {

                    FontWeight.SemiBold

                } else {

                    FontWeight.Normal
                }
            )

            Text(

                text = when (tema) {

                    TemaMoni.SISTEMA ->

                        "Utiliza la apariencia de Android"

                    TemaMoni.CLARO ->

                        "Mantiene siempre el tema claro"

                    TemaMoni.OSCURO ->

                        "Mantiene siempre el tema oscuro"
                },

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme
                    .onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FilaInformacionConfiguracion(

    titulo: String,

    valor: String

) {

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(

            text = titulo,

            modifier = Modifier.weight(1f),

            color = MaterialTheme.colorScheme
                .onSurfaceVariant
        )

        Text(

            text = valor,

            fontWeight = FontWeight.SemiBold
        )
    }
}

// ==========================================
// OBTENER VERSION INSTALADA
// ==========================================

@Suppress("DEPRECATION")
private fun obtenerVersion(
    context: Context
): String {

    return runCatching {

        context.packageManager.getPackageInfo(

            context.packageName,

            0

        ).versionName ?: "No disponible"

    }.getOrDefault(
        "No disponible"
    )
}