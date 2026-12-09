package com.enleam.moni.ui.screens.reportes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.*
import com.enleam.moni.viewmodel.ReportesViewModel

@Composable
fun ReportesScreen(

    usuario: UsuarioSesion

) {

    val context = LocalContext.current.applicationContext

    val factory = remember(

        context,

        usuario.usuarioId

    ) {

        ReportesViewModel.factory(

            context = context,

            usuarioId = usuario.usuarioId
        )
    }

    val reportesViewModel: ReportesViewModel =
        viewModel(

            key = "reportes_${usuario.usuarioId}",

            factory = factory
        )

    val estado by reportesViewModel.uiState
        .collectAsStateWithLifecycle()

    val reporte = estado.reporte

    // Actualizar fecha al regresar a la pantalla
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        reportesViewModel.actualizarFecha()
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

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(

                    text = "Reportes",

                    style = MaterialTheme.typography
                        .headlineMedium,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = "Conoce cómo evolucionan tus finanzas",

                    style = MaterialTheme.typography
                        .bodyMedium,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }
        }

        // ==========================================
        // SELECTOR DE MES
        // ==========================================

        item {

            SelectorPeriodoReporte(

                periodo = estado.periodo,

                esMesActual = estado.esMesActual,

                puedeAvanzar = estado.puedeAvanzar,

                puedeRetroceder = estado.puedeRetroceder,

                onAnterior =
                    reportesViewModel::mesAnterior,

                onSiguiente =
                    reportesViewModel::mesSiguiente,

                onMesActual =
                    reportesViewModel::irMesActual
            )
        }

        when {

            // ==========================================
            // CARGA
            // ==========================================

            estado.cargando -> {

                item {

                    MoniLoading(

                        mensaje = "Generando reportes financieros..."
                    )
                }
            }

            // ==========================================
            // ERROR
            // ==========================================

            estado.error != null -> {

                item {

                    MoniEmptyState(

                        titulo = "No se pudieron cargar los reportes",

                        descripcion = estado.error ?: "",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion =
                            reportesViewModel::reintentar
                    )
                }
            }

            // ==========================================
            // INFORMACION FINANCIERA
            // ==========================================

            reporte != null -> {

                // Balance y tasa de ahorro
                item {

                    TarjetaBalanceReporte(

                        reporte = reporte.mensual
                    )
                }

                // Ingresos y gastos
                item {

                    TarjetasTotalesReporte(

                        reporte = reporte.mensual
                    )
                }

                // Aviso cuando no existen movimientos
                if (!reporte.mensual.tieneMovimientos) {

                    item {

                        MoniEmptyState(

                            titulo = "Sin movimientos en este mes",

                            descripcion =
                                "Selecciona otro periodo para consultar tus registros anteriores.",

                            simbolo = "S/"
                        )
                    }
                }

                // Grafico circular por categorias
                item {

                    TarjetaDistribucionReporte(

                        categorias =
                            estado.categoriasDistribucion,

                        totalCentimos =
                            estado.totalDistribucionCentimos,

                        tipo = estado.tipoDistribucion,

                        onTipoChange =
                            reportesViewModel::seleccionarDistribucion
                    )
                }

                // Indicadores adicionales
                item {

                    IndicadoresReporte(

                        reporte = reporte.mensual
                    )
                }

                // Comparacion con el mes anterior
                item {

                    TarjetaComparacionMensual(

                        reporte = reporte,

                        esPeriodoParcial =
                            estado.esPeriodoParcial
                    )
                }

                // Evolucion de ingresos y gastos
                item {

                    TarjetaEvolucionReporte(

                        meses = reporte.evolucionMensual
                    )
                }

                // Evolucion del balance
                item {

                    TarjetaEvolucionBalance(

                        meses = reporte.evolucionMensual
                    )
                }
            }
        }

        // Nota informativa
        item {

            Text(

                text = "Los reportes se generan a partir de tus " +
                        "movimientos registrados. Las reservas de metas " +
                        "de ahorro y los presupuestos no se contabilizan " +
                        "como gastos.",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }
}