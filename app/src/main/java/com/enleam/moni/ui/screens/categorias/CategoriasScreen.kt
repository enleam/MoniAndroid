package com.enleam.moni.ui.screens.categorias

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enleam.moni.data.local.entities.CategoriaEntity
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.domain.models.UsuarioSesion
import com.enleam.moni.ui.components.*
import com.enleam.moni.util.CategoriaColorUtils
import com.enleam.moni.viewmodel.CategoriasViewModel

@Composable
fun CategoriasScreen(
    usuario: UsuarioSesion,
    onVolver: () -> Unit
) {

    val context = LocalContext.current.applicationContext

    val factory = remember(context, usuario.usuarioId) {

        CategoriasViewModel.factory(
            context = context,
            usuarioId = usuario.usuarioId
        )
    }

    val categoriasViewModel: CategoriasViewModel =
        viewModel(
            key = "categorias_${usuario.usuarioId}",
            factory = factory
        )

    val estado by categoriasViewModel.uiState
        .collectAsStateWithLifecycle()

    var categoriaConfirmarId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val categoriaConfirmar = estado.categorias
        .firstOrNull {
            it.categoriaId == categoriaConfirmarId
        }

    BackHandler(enabled = estado.procesando) {
        // Evitar retroceder mientras se guarda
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
                titulo = "Categorías",

                subtitulo =
                    "Personaliza tus ingresos y gastos",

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
                        mensaje = "Cargando categorías..."
                    )
                }
            }

            estado.errorCarga != null -> {

                item {

                    MoniEmptyState(
                        titulo =
                            "No se pudieron cargar las categorías",

                        descripcion =
                            estado.errorCarga ?: "",

                        simbolo = "!",

                        textoAccion = "Reintentar",

                        onAccion = {

                            categoriasViewModel.reintentar()
                        }
                    )
                }
            }

            else -> {

                // Nueva categoria
                item {

                    MoniActionButton(
                        texto = "+ Nueva categoría",

                        habilitado = !estado.procesando,

                        onClick = {

                            categoriasViewModel.nuevaCategoria()
                        }
                    )
                }

                // Filtros de ingresos y gastos
                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        TipoMovimiento.entries.forEach { tipo ->

                            FilterChip(
                                selected =
                                    estado.tipoSeleccionado == tipo,

                                onClick = {

                                    categoriasViewModel
                                        .seleccionarTipo(tipo)
                                },

                                enabled = !estado.procesando,

                                modifier = Modifier.weight(1f),

                                label = {

                                    Box(
                                        modifier =
                                            Modifier.fillMaxWidth(),

                                        contentAlignment =
                                            Alignment.Center
                                    ) {

                                        Text(
                                            if (
                                                tipo ==
                                                TipoMovimiento.INGRESO
                                            ) {
                                                "Ingresos"
                                            } else {
                                                "Gastos"
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                // Mostrar categorias desactivadas
                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = "Mostrar desactivadas",
                                style = MaterialTheme.typography
                                    .titleSmall
                            )

                            Text(
                                text =
                                    "${estado.cantidadInactivas} desactivadas",

                                style = MaterialTheme.typography
                                    .bodySmall,

                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = estado.mostrarInactivas,

                            onCheckedChange = {

                                categoriasViewModel
                                    .mostrarInactivas(it)
                            },

                            enabled = !estado.procesando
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

                                        categoriasViewModel
                                            .limpiarMensajes()
                                    }
                                ) {

                                    Text("Cerrar")
                                }
                            }
                        }
                    }
                }

                // Mostrar errores fuera del formulario
                if (estado.formulario == null) {

                    estado.error?.let { error ->

                        item {

                            Text(
                                text = error,

                                color =
                                    MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                if (estado.procesando) {

                    item {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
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
                            text = if (
                                estado.mostrarInactivas
                            ) {
                                "Categorías desactivadas"
                            } else {
                                "Categorías activas"
                            },

                            style = MaterialTheme.typography
                                .titleMedium,

                            fontWeight = FontWeight.SemiBold,

                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text =
                                "${estado.categoriasFiltradas.size} registros",

                            style = MaterialTheme.typography
                                .bodySmall,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                // Estado vacio
                if (estado.categoriasFiltradas.isEmpty()) {

                    item {

                        MoniEmptyState(
                            titulo = if (
                                estado.mostrarInactivas
                            ) {
                                "Sin categorías desactivadas"
                            } else {
                                "Sin categorías activas"
                            },

                            descripcion = if (
                                estado.mostrarInactivas
                            ) {
                                "Aquí aparecerán las categorías que desactives."
                            } else {
                                "Crea o reactiva una categoría para registrar nuevos movimientos."
                            },

                            simbolo = "C"
                        )
                    }

                } else {

                    // Listado de categorias
                    items(
                        items = estado.categoriasFiltradas,

                        key = {
                            it.categoriaId
                        }
                    ) { categoria ->

                        CategoriaItem(
                            categoria = categoria,

                            habilitado = !estado.procesando,

                            onEditar = {

                                categoriasViewModel
                                    .editarCategoria(categoria)
                            },

                            onCambiarEstado = {

                                categoriasViewModel
                                    .limpiarMensajes()

                                categoriaConfirmarId =
                                    categoria.categoriaId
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

    // Formulario de creacion o edicion
    estado.formulario?.let { formulario ->

        CategoriaFormularioDialog(
            formulario = formulario,

            procesando = estado.procesando,

            error = estado.error,

            onNombreChange =
                categoriasViewModel::cambiarNombre,

            onTipoChange =
                categoriasViewModel::cambiarTipoFormulario,

            onColorChange =
                categoriasViewModel::cambiarColor,

            onGuardar =
                categoriasViewModel::guardarCategoria,

            onCancelar =
                categoriasViewModel::cerrarFormulario,

            onDesactivar = if (formulario.esEdicion) {

                {

                    categoriaConfirmarId =
                        formulario.categoriaId

                    categoriasViewModel.cerrarFormulario()
                }

            } else {

                null
            }
        )
    }

    // Confirmar desactivacion o reactivacion
    if (categoriaConfirmar != null) {

        val desactivar = categoriaConfirmar.activo

        MoniConfirmDialog(
            titulo = if (desactivar) {
                "Desactivar categoría"
            } else {
                "Reactivar categoría"
            },

            mensaje = if (desactivar) {

                "¿Deseas desactivar ${categoriaConfirmar.nombre}? " +
                        "Los movimientos anteriores se conservarán, " +
                        "pero no podrás utilizar esta categoría " +
                        "en nuevos movimientos."

            } else {

                "¿Deseas reactivar ${categoriaConfirmar.nombre}? " +
                        "Volverá a estar disponible para nuevos movimientos."
            },

            textoConfirmar = if (desactivar) {
                "Desactivar"
            } else {
                "Reactivar"
            },

            accionPeligrosa = desactivar,

            onConfirmar = {

                categoriaConfirmarId = null

                categoriasViewModel.cambiarEstadoCategoria(
                    categoriaConfirmar
                )
            },

            onCancelar = {

                categoriaConfirmarId = null
            }
        )
    }
}

// ==========================================
// COMPONENTE INDIVIDUAL DE CATEGORIA
// ==========================================

@Composable
private fun CategoriaItem(
    categoria: CategoriaEntity,
    habilitado: Boolean,
    onEditar: () -> Unit,
    onCambiarEstado: () -> Unit
) {

    val color = CategoriaColorUtils.obtenerColor(
        categoria.color
    )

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
                .padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            color.copy(alpha = 0.15f),
                            MaterialTheme.shapes.medium
                        ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(color, CircleShape)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = categoria.nombre,

                        style = MaterialTheme.typography
                            .titleMedium,

                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = if (categoria.activo) {
                            "Activa"
                        } else {
                            "Desactivada"
                        },

                        style = MaterialTheme.typography
                            .bodySmall,

                        color = if (categoria.activo) {

                            MaterialTheme.colorScheme.tertiary

                        } else {

                            MaterialTheme.colorScheme
                                .onSurfaceVariant
                        }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.End
            ) {

                if (categoria.activo) {

                    TextButton(
                        onClick = onEditar,
                        enabled = habilitado
                    ) {

                        Text("Editar")
                    }
                }

                TextButton(
                    onClick = onCambiarEstado,

                    enabled = habilitado,

                    colors = ButtonDefaults.textButtonColors(

                        contentColor = if (categoria.activo) {

                            MaterialTheme.colorScheme.error

                        } else {

                            MaterialTheme.colorScheme.primary
                        }
                    )
                ) {

                    Text(
                        if (categoria.activo) {
                            "Desactivar"
                        } else {
                            "Reactivar"
                        }
                    )
                }
            }
        }
    }
}