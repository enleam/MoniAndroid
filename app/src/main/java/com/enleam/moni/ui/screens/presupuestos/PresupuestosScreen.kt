package com.enleam.moni.ui.screens.presupuestos

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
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
import com.enleam.moni.viewmodel.PresupuestosViewModel

@Composable
fun PresupuestosScreen(
    usuario: UsuarioSesion,
    onVolver: () -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(
        context,
        usuario.usuarioId
    ) {

        PresupuestosViewModel.factory(
            context = context,
            usuarioId = usuario.usuarioId
        )
    }

    val presupuestosViewModel: PresupuestosViewModel =
        viewModel(
            key = "presupuestos_${usuario.usuarioId}",
            factory = factory
        )

    val estado by presupuestosViewModel.uiState
        .collectAsStateWithLifecycle()

    var presupuestoEliminarId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val presupuestoEliminar =
        estado.resumen.presupuestos.firstOrNull {

            it.presupuesto.presupuestoId ==
                    presupuestoEliminarId
        }

    // Actualizar fecha cuando se regresa a la pantalla
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        presupuestosViewModel.actualizarFecha()
    }

    BackHandler(
        enabled = estado.procesando
    ) {
        // Evitar salir durante una operacion
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(20.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // Encabezado
        item {

            MoniHeader(
                titulo = "Presupuestos",

                subtitulo =
                    "Controla tus gastos mensuales",

                onVolver = {

                    if (!estado.procesando) {
                        onVolver()
                    }
                }
            )
        }

        // Selector de periodo
        item {

            SelectorPeriodoPresupuesto(
                periodo = estado.periodo,

                esMesActual = estado.esMesActual,

                habilitado = !estado.procesando &&
                        estado.formulario == null,

                onAnterior = {
                    presupuestosViewModel.mesAnterior()
                },

                onSiguiente = {
                    presupuestosViewModel.mesSiguiente()
                },

                onMesActual = {
                    presupuestosViewModel.irMesActual()
                }
            )
        }

        when {

            estado.cargando -> {

                item {

                    MoniLoading(
                        mensaje = "Cargando presupuestos..."
                    )
                }
            }

            estado.errorCarga != null -> {

                item {

                    MoniEmptyState(
                        titulo =
                            "No se pudieron cargar los presupuestos",

                        descripcion =
                            estado.errorCarga ?: "",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion = {
                            presupuestosViewModel.reintentar()
                        }
                    )
                }
            }

            else -> {

                // Resumen general
                item {

                    TarjetaResumenPresupuestos(
                        resumen = estado.resumen
                    )
                }

                // Crear presupuesto
                item {

                    MoniActionButton(
                        texto = "+ Nuevo presupuesto",

                        habilitado = !estado.procesando &&
                                estado.categoriasDisponibles.isNotEmpty(),

                        onClick = {
                            presupuestosViewModel.nuevoPresupuesto()
                        }
                    )
                }

                if (estado.categoriasDisponibles.isEmpty()) {

                    item {

                        Text(
                            text = "No tienes más categorías de gasto " +
                                    "disponibles para presupuestar en este mes.",

                            style = MaterialTheme.typography.bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                // Mensajes de confirmacion
                estado.mensaje?.let { mensaje ->

                    item {

                        Card(
                            modifier = Modifier.fillMaxWidth(),

                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme
                                        .primaryContainer,

                                contentColor =
                                    MaterialTheme.colorScheme
                                        .onPrimaryContainer
                            )
                        ) {

                            Row(
                                modifier = Modifier.padding(12.dp),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = mensaje,

                                    modifier = Modifier.weight(1f),

                                    style = MaterialTheme.typography
                                        .bodySmall
                                )

                                TextButton(
                                    onClick = {
                                        presupuestosViewModel
                                            .limpiarMensajes()
                                    }
                                ) {

                                    Text("Cerrar")
                                }
                            }
                        }
                    }
                }

                // Errores fuera del formulario
                if (estado.formulario == null) {

                    estado.error?.let { error ->

                        item {

                            Text(
                                text = error,

                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Encabezado del listado
                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Mis presupuestos",

                            style = MaterialTheme.typography
                                .titleMedium,

                            fontWeight = FontWeight.SemiBold,

                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "${estado.resumen.cantidadPresupuestos} registros",

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                if (
                    estado.resumen.presupuestos.isEmpty()
                ) {

                    item {

                        MoniEmptyState(
                            titulo = "Aún no tienes presupuestos",

                            descripcion =
                                "Establece límites para tus categorías de gasto y controla tus finanzas.",

                            simbolo = "S/"
                        )
                    }

                } else {

                    // Listado de presupuestos
                    items(

                        items = estado.resumen.presupuestos,

                        key = {
                            it.presupuesto.presupuestoId
                        }

                    ) { detalle ->

                        PresupuestoItem(

                            detalle = detalle,

                            habilitado = !estado.procesando,

                            onEditar = {

                                presupuestosViewModel
                                    .editarPresupuesto(detalle)
                            },

                            onEliminar = {

                                presupuestosViewModel
                                    .limpiarMensajes()

                                presupuestoEliminarId =
                                    detalle.presupuesto.presupuestoId
                            }
                        )
                    }
                }
            }
        }

        item {

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }
    }

    // Formulario de registro y edicion
    if (estado.formulario != null) {

        PresupuestoFormularioDialog(

            estado = estado,

            onCategoriaChange =
                presupuestosViewModel::cambiarCategoria,

            onMontoChange =
                presupuestosViewModel::cambiarMonto,

            onGuardar =
                presupuestosViewModel::guardarPresupuesto,

            onCancelar =
                presupuestosViewModel::cerrarFormulario
        )
    }

    // Confirmacion de eliminacion
    if (presupuestoEliminar != null) {

        MoniConfirmDialog(

            titulo = "Eliminar presupuesto",

            mensaje = "¿Deseas eliminar el presupuesto de " +
                    "${presupuestoEliminar.nombreCategoria}? " +
                    "Los movimientos asociados se conservarán.",

            textoConfirmar = "Eliminar",

            accionPeligrosa = true,

            onConfirmar = {

                presupuestoEliminarId = null

                presupuestosViewModel.eliminarPresupuesto(
                    presupuestoEliminar.presupuesto.presupuestoId
                )
            },

            onCancelar = {

                presupuestoEliminarId = null
            }
        )
    }

    // Bloquear interacciones durante la eliminacion
    if (
        estado.procesando &&
        estado.formulario == null
    ) {

        AlertDialog(
            onDismissRequest = {},

            title = {
                Text("Procesando")
            },

            text = {

                MoniLoading(
                    mensaje = "Actualizando presupuestos..."
                )
            },

            confirmButton = {}
        )
    }
}