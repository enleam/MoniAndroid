package com.enleam.moni.ui.screens.mas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.ui.navigation.MoniRoutes

private data class OpcionMenu(
    val titulo: String,
    val descripcion: String,
    val ruta: String,
    val simbolo: String
)

@Composable
fun MasScreen(
    onNavigate: (String) -> Unit
) {

    val opciones = listOf(

        OpcionMenu(
            titulo = "Categorías",
            descripcion = "Personaliza tus ingresos y gastos",
            ruta = MoniRoutes.CATEGORIAS,
            simbolo = "C"
        ),

        OpcionMenu(
            titulo = "Presupuestos",
            descripcion = "Controla tus límites mensuales",
            ruta = MoniRoutes.PRESUPUESTOS,
            simbolo = "P"
        ),

        OpcionMenu(
            titulo = "Metas de ahorro",
            descripcion = "Alcanza tus objetivos financieros",
            ruta = MoniRoutes.METAS,
            simbolo = "M"
        ),

        OpcionMenu(
            titulo = "Historial",
            descripcion = "Consulta movimientos de otros meses",
            ruta = MoniRoutes.HISTORIAL,
            simbolo = "H"
        ),

        OpcionMenu(
            titulo = "Mi perfil",
            descripcion = "Administra tu cuenta y contraseña",
            ruta = MoniRoutes.PERFIL,
            simbolo = "U"
        ),

        OpcionMenu(
            titulo = "Configuración",
            descripcion = "Personaliza tu experiencia en Moni",
            ruta = MoniRoutes.CONFIGURACION,
            simbolo = "A"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Más opciones",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Administra tus finanzas y tu cuenta",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        opciones.forEach { opcion ->

            OpcionMenuCard(
                opcion = opcion,
                onClick = {
                    onNavigate(opcion.ruta)
                }
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Moni · Versión 1.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )
    }
}

@Composable
private fun OpcionMenuCard(
    opcion: OpcionMenu,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        shape = MaterialTheme.shapes.large
    ) {

        Row(
            modifier = Modifier.padding(16.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Surface(
                modifier = Modifier.size(46.dp),

                shape = MaterialTheme.shapes.medium,

                color =
                    MaterialTheme.colorScheme.primaryContainer
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = opcion.simbolo,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = opcion.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = opcion.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }

            Text(
                text = "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}