package com.enleam.moni.ui.screens.metas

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
import com.enleam.moni.util.MonedaUtils
import com.enleam.moni.viewmodel.FiltroMeta
import com.enleam.moni.viewmodel.MetasAhorroViewModel
import com.enleam.moni.viewmodel.TipoOperacionAhorro

@Composable
fun MetasAhorroScreen(
    usuario: UsuarioSesion,
    onVolver: () -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(context, usuario.usuarioId) {

        MetasAhorroViewModel.factory(
            context = context,
            usuarioId = usuario.usuarioId
        )
    }

    val metasViewModel: MetasAhorroViewModel =
        viewModel(
            key = "metas_${usuario.usuarioId}",
            factory = factory
        )

    val estado by metasViewModel.uiState
        .collectAsStateWithLifecycle()

    var metaCancelarId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val metaCancelar = estado.resumen.metas.firstOrNull {

        it.meta.metaId == metaCancelarId &&
                !it.estaCancelada
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {

        metasViewModel.actualizarFecha()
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
                titulo = "Metas de ahorro",

                subtitulo =
                    "Convierte tus objetivos en realidad",

                onVolver = {

                    if (!estado.procesando) {
                        onVolver()
                    }
                }
            )
        }

        when {

            estado.cargando -> {

                item {

                    MoniLoading(
                        mensaje = "Cargando metas de ahorro..."
                    )
                }
            }

            estado.errorCarga != null -> {

                item {

                    MoniEmptyState(
                        titulo = "No se pudieron cargar las metas",

                        descripcion = estado.errorCarga ?: "",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion = metasViewModel::reintentar
                    )
                }
            }

            else -> {

                // Resumen financiero
                item {

                    TarjetaResumenMetas(
                        resumen = estado.resumen
                    )
                }

                // Nueva meta
                item {

                    MoniActionButton(
                        texto = "+ Nueva meta",

                        habilitado = !estado.procesando,

                        onClick = metasViewModel::nuevaMeta
                    )
                }

                // Filtros
                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        FiltroMeta.entries.forEach { filtro ->

                            FilterChip(
                                selected = estado.filtro == filtro,

                                onClick = {

                                    metasViewModel.seleccionarFiltro(
                                        filtro
                                    )
                                },

                                enabled = !estado.procesando,

                                modifier = Modifier.weight(1f),

                                label = {

                                    Box(
                                        modifier = Modifier.fillMaxWidth(),

                                        contentAlignment = Alignment.Center
                                    ) {

                                        Text(
                                            text = filtro.etiqueta,

                                            style = MaterialTheme.typography
                                                .labelLarge,

                                            maxLines = 1
                                        )
                                    }
                                }
                            )
                        }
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
                                    onClick =
                                        metasViewModel::limpiarMensajes
                                ) {

                                    Text("Cerrar")
                                }
                            }
                        }
                    }
                }

                // Errores fuera de los formularios
                if (
                    estado.formulario == null &&
                    estado.operacion == null
                ) {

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
                            text = when (estado.filtro) {

                                FiltroMeta.ACTIVAS ->
                                    "Metas en progreso"

                                FiltroMeta.COMPLETADAS ->
                                    "Metas completadas"
                            },

                            style = MaterialTheme.typography
                                .titleMedium,

                            fontWeight = FontWeight.SemiBold,

                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = if (estado.metasFiltradas.size == 1) {
                                "1 meta"
                            } else {
                                "${estado.metasFiltradas.size} metas"
                            },

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                if (estado.metasFiltradas.isEmpty()) {

                    item {

                        MoniEmptyState(
                            titulo = when (estado.filtro) {

                                FiltroMeta.ACTIVAS ->
                                    "Sin metas en progreso"

                                FiltroMeta.COMPLETADAS ->
                                    "Sin metas completadas"
                            },

                            descripcion = when (estado.filtro) {

                                FiltroMeta.ACTIVAS ->
                                    "Crea una meta y comienza a ahorrar."

                                FiltroMeta.COMPLETADAS ->
                                    "Aquí aparecerán tus objetivos alcanzados."
                            },

                            simbolo = "S/"
                        )
                    }

                } else {

                    items(
                        items = estado.metasFiltradas,

                        key = {
                            it.meta.metaId
                        }
                    ) { detalle ->

                        MetaAhorroItem(

                            detalle = detalle,

                            fechaActual = estado.fechaActual,

                            habilitado = !estado.procesando,

                            onAgregar = {

                                metasViewModel.abrirOperacion(
                                    detalle,
                                    TipoOperacionAhorro.APORTE
                                )
                            },

                            onRetirar = {

                                metasViewModel.abrirOperacion(
                                    detalle,
                                    TipoOperacionAhorro.RETIRO
                                )
                            },

                            onEditar = {

                                metasViewModel.editarMeta(detalle)
                            },

                            onCancelar = {

                                metasViewModel.limpiarMensajes()

                                metaCancelarId = detalle.meta.metaId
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

    // Formulario de creacion y edicion
    if (estado.formulario != null) {

        MetaAhorroFormularioDialog(
            estado = estado,

            onNombreChange =
                metasViewModel::cambiarNombre,

            onDescripcionChange =
                metasViewModel::cambiarDescripcion,

            onObjetivoChange =
                metasViewModel::cambiarObjetivo,

            onFechaChange =
                metasViewModel::cambiarFecha,

            onGuardar =
                metasViewModel::guardarMeta,

            onCancelar =
                metasViewModel::cerrarFormulario
        )
    }

    // Agregar o retirar dinero
    if (estado.operacion != null) {

        OperacionAhorroDialog(
            estado = estado,

            onMontoChange =
                metasViewModel::cambiarMontoOperacion,

            onConfirmar =
                metasViewModel::confirmarOperacion,

            onCancelar =
                metasViewModel::cerrarOperacion
        )
    }

    // Confirmar eliminacion de meta
    if (metaCancelar != null) {

        val montoLiberado = MonedaUtils.formatear(
            metaCancelar.reservadoCentimos
        )

        MoniConfirmDialog(

            titulo = "Eliminar meta",

            mensaje = "¿Deseas eliminar la meta " +
                    "${metaCancelar.meta.nombre}? " +
                    "Se liberarán $montoLiberado y volverán " +
                    "a formar parte de tu saldo disponible. " +
                    "Esta acción no se puede revertir.",

            textoConfirmar = "Eliminar",

            accionPeligrosa = true,

            onConfirmar = {

                metaCancelarId = null

                metasViewModel.eliminarMeta(
                    metaCancelar.meta.metaId
                )
            },

            onCancelar = {

                metaCancelarId = null
            }
        )
    }

    // Bloquear interacciones durante la cancelacion
    if (
        estado.procesando &&
        estado.formulario == null &&
        estado.operacion == null
    ) {

        AlertDialog(
            onDismissRequest = {},

            title = {
                Text("Procesando")
            },

            text = {

                MoniLoading(
                    mensaje = "Actualizando metas..."
                )
            },

            confirmButton = {}
        )
    }
}