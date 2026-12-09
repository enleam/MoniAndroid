package com.enleam.moni.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.MoniActionButton
import com.enleam.moni.ui.components.MoniEmptyState
import com.enleam.moni.ui.components.MoniLoading
import com.enleam.moni.ui.components.MoniSectionHeader
import com.enleam.moni.ui.components.MovimientoItem
import com.enleam.moni.ui.components.ResumenIngresosGastos
import com.enleam.moni.ui.components.TarjetaBalanceMensual
import com.enleam.moni.viewmodel.DashboardViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

import com.enleam.moni.ui.components.TarjetaResumenMetas
import com.enleam.moni.ui.components.TarjetaMetaPrincipalDashboard

import com.enleam.moni.ui.theme.LocalConfiguracionMoni

@Composable
fun DashboardScreen(
    usuario: UsuarioSesion,
    onMovimientos: () -> Unit,
    onPerfil: () -> Unit,
    onNuevoMovimiento: () -> Unit,
    onEditarMovimiento: (Long) -> Unit,
    onMetas: () -> Unit
) {
    val controlConfiguracion =
        LocalConfiguracionMoni.current

    val ocultarImportes =
        controlConfiguracion.estado.ocultarImportes

    val context = LocalContext.current.applicationContext

    val factory = remember(context, usuario.usuarioId) {

        DashboardViewModel.factory(
            context = context,
            usuarioId = usuario.usuarioId
        )
    }

    val dashboardViewModel: DashboardViewModel = viewModel(
        key = "dashboard_${usuario.usuarioId}",
        factory = factory
    )

    val estado by dashboardViewModel.uiState
        .collectAsStateWithLifecycle()

    // Actualizar fecha al regresar a la pantalla
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        dashboardViewModel.actualizarFecha()
    }

    val locale = Locale.forLanguageTag("es-PE")

    val periodo = estado.fechaActual
        .format(
            DateTimeFormatter.ofPattern(
                "MMMM yyyy",
                locale
            )
        )
        .replaceFirstChar {

            it.titlecase(locale)
        }

    val datos = estado.datos

    val resumenMetas = estado.resumenMetas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // Encabezado principal
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Moni",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            FilledTonalIconButton(
                onClick = onPerfil,

                modifier = Modifier
                    .size(44.dp)
                    .semantics {
                        contentDescription = "Mi perfil"
                    }
            ) {

                Text(
                    text = usuario.nombre
                        .take(1)
                        .uppercase(),

                    style = MaterialTheme.typography.titleLarge,

                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Saludo al usuario
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = "¡Hola, ${usuario.nombre}!",

                style = MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Así van tus finanzas este mes",

                style = MaterialTheme.typography.bodyMedium,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        MoniActionButton(
            texto = "+ Nuevo movimiento",
            onClick = onNuevoMovimiento
        )

        if (!ocultarImportes) {

            TextButton(

                onClick = {

                    controlConfiguracion
                        .cambiarOcultarImportes(true)
                },

                modifier = Modifier.align(Alignment.End)

            ) {

                Text("Ocultar datos financieros")
            }
        }

        when {
            // Modo privacidad
            ocultarImportes -> {

                TarjetaPrivacidadDashboard(

                    onMostrar = {

                        controlConfiguracion
                            .cambiarOcultarImportes(false)
                    }
                )
            }

            // Mostrar indicador de carga
            estado.cargando -> {

                MoniLoading(
                    mensaje = "Cargando tus finanzas..."
                )
            }

            // Mostrar mensaje de error
            estado.error != null -> {

                MoniEmptyState(
                    titulo = "No se pudo cargar el dashboard",

                    descripcion = estado.error
                        ?: "Inténtalo nuevamente.",

                    simbolo = "!",

                    textoAccion = "Reintentar",

                    onAccion = {

                        dashboardViewModel.reintentar()
                    }
                )
            }

            // Mostrar informacion financiera real
            datos != null && resumenMetas != null -> {

                TarjetaResumenMetas(
                    resumen = resumenMetas,
                    esDashboard = true,
                    periodo = periodo
                )

                ResumenIngresosGastos(
                    resumen = datos.resumenMensual
                )

                TarjetaBalanceMensual(
                    resumen = datos.resumenMensual
                )

                TarjetaMetaPrincipalDashboard(
                    resumen = resumenMetas,
                    onVerMetas = onMetas
                )

                MoniSectionHeader(
                    titulo = "Últimos movimientos",

                    textoAccion = "Ver todos",

                    onAccion = onMovimientos
                )

                if (datos.movimientosRecientes.isEmpty()) {

                    MoniEmptyState(
                        titulo = "Aún no tienes movimientos",

                        descripcion =
                            "Registra tus ingresos y gastos para comenzar a organizar tus finanzas.",

                        simbolo = "S/"
                    )

                } else {

                    datos.movimientosRecientes.forEach { item ->

                        MovimientoItem(
                            movimiento = item.movimiento,

                            nombreCategoria = item.nombreCategoria,

                            colorCategoria = item.colorCategoria,

                            onClick = {

                                onEditarMovimiento(
                                    item.movimiento.movimientoId
                                )
                            }
                        )
                    }
                }

                MoniActionButton(
                    texto = "Ir a movimientos",

                    onClick = onMovimientos
                )
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )
    }
}

// ==========================================
// TARJETA DE PRIVACIDAD
// ==========================================

@Composable
private fun TarjetaPrivacidadDashboard(

    onMostrar: () -> Unit

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.extraLarge,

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
                .padding(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(

                text = "Saldo disponible",

                style = MaterialTheme.typography.titleMedium
            )

            Text(

                text = "S/ ••••••",

                style = MaterialTheme.typography.displaySmall,

                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(

                color = MaterialTheme.colorScheme
                    .onPrimaryContainer.copy(alpha = 0.2f)
            )

            Text(

                text = "Modo privacidad activado",

                style = MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.SemiBold
            )

            Text(

                text = "Tus saldos, ingresos, gastos, metas " +
                        "y movimientos recientes están ocultos.",

                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedButton(

                onClick = onMostrar,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.outlinedButtonColors(

                    contentColor = MaterialTheme.colorScheme
                        .onPrimaryContainer
                )
            ) {

                Text("Mostrar datos financieros")
            }
        }
    }
}