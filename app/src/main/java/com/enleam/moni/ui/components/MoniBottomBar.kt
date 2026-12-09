package com.enleam.moni.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.enleam.moni.ui.navigation.MoniRoutes

private data class NavigationItem(
    val ruta: String,
    val titulo: String
)

private val navigationItems = listOf(
    NavigationItem(MoniRoutes.DASHBOARD, "Inicio"),
    NavigationItem(MoniRoutes.MOVIMIENTOS, "Movimientos"),
    NavigationItem(MoniRoutes.REPORTES, "Reportes"),
    NavigationItem(MoniRoutes.MAS, "Más")
)

@Composable
fun MoniBottomBar(
    rutaActual: String?,
    onNavigate: (String) -> Unit
) {

    val rutaSeleccionada = when (rutaActual) {

        MoniRoutes.DASHBOARD ->
            MoniRoutes.DASHBOARD

        MoniRoutes.MOVIMIENTOS ->
            MoniRoutes.MOVIMIENTOS

        MoniRoutes.REPORTES ->
            MoniRoutes.REPORTES

        else -> MoniRoutes.MAS
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {

        navigationItems.forEach { item ->

            val seleccionado =
                rutaSeleccionada == item.ruta

            NavigationBarItem(
                selected = seleccionado,

                onClick = {
                    onNavigate(item.ruta)
                },

                icon = {

                    MoniNavigationIcon(
                        ruta = item.ruta,
                        color = if (seleccionado) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                },

                label = {

                    Text(
                        text = item.titulo,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },

                alwaysShowLabel = true,

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor =
                        MaterialTheme.colorScheme.primary,

                    selectedTextColor =
                        MaterialTheme.colorScheme.primary,

                    indicatorColor =
                        MaterialTheme.colorScheme.secondaryContainer,

                    unselectedIconColor =
                        MaterialTheme.colorScheme.onSurfaceVariant,

                    unselectedTextColor =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun MoniNavigationIcon(
    ruta: String,
    color: Color
) {

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val unidad = size.width / 24f

        val grosor = 1.8f * unidad

        fun punto(x: Float, y: Float): Offset {
            return Offset(
                x * unidad,
                y * unidad
            )
        }

        fun linea(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {

            drawLine(
                color = color,
                start = punto(x1, y1),
                end = punto(x2, y2),
                strokeWidth = grosor,
                cap = StrokeCap.Round
            )
        }

        when (ruta) {

            MoniRoutes.DASHBOARD -> {

                // Icono de inicio
                val casa = Path().apply {

                    moveTo(3f * unidad, 10f * unidad)
                    lineTo(12f * unidad, 3f * unidad)
                    lineTo(21f * unidad, 10f * unidad)
                    lineTo(19f * unidad, 10f * unidad)
                    lineTo(19f * unidad, 21f * unidad)
                    lineTo(5f * unidad, 21f * unidad)
                    lineTo(5f * unidad, 10f * unidad)
                    close()
                }

                drawPath(
                    path = casa,
                    color = color,
                    style = Stroke(width = grosor)
                )

                linea(10f, 21f, 10f, 15f)
                linea(10f, 15f, 14f, 15f)
                linea(14f, 15f, 14f, 21f)
            }

            MoniRoutes.MOVIMIENTOS -> {

                // Flechas de ingresos y gastos
                linea(3f, 7f, 21f, 7f)
                linea(16f, 3f, 21f, 7f)
                linea(21f, 7f, 16f, 11f)

                linea(21f, 17f, 3f, 17f)
                linea(8f, 13f, 3f, 17f)
                linea(3f, 17f, 8f, 21f)
            }

            MoniRoutes.REPORTES -> {

                // Grafico circular
                drawCircle(
                    color = color,
                    radius = 9f * unidad,
                    center = punto(12f, 12f),
                    style = Stroke(width = grosor)
                )

                linea(12f, 3f, 12f, 12f)
                linea(12f, 12f, 21f, 12f)
            }

            else -> {

                // Cuadricula de opciones
                for (fila in 0..1) {

                    for (columna in 0..1) {

                        drawRect(
                            color = color,
                            topLeft = punto(
                                3f + columna * 10f,
                                3f + fila * 10f
                            ),
                            size = Size(
                                7f * unidad,
                                7f * unidad
                            ),
                            style = Stroke(width = grosor)
                        )
                    }
                }
            }
        }
    }
}