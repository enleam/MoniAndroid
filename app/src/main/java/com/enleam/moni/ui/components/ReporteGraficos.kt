package com.enleam.moni.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enleam.moni.domain.models.ReporteCategoria
import com.enleam.moni.domain.models.ReporteMensual
import com.enleam.moni.domain.models.TipoMovimiento
import com.enleam.moni.util.CategoriaColorUtils
import com.enleam.moni.util.MonedaUtils
import java.time.format.DateTimeFormatter
import java.util.Locale

// ==========================================
// DISTRIBUCION POR CATEGORIAS
// ==========================================

@Composable
fun TarjetaDistribucionReporte(

    categorias: List<ReporteCategoria>,

    totalCentimos: Long,

    tipo: TipoMovimiento,

    onTipoChange: (TipoMovimiento) -> Unit

) {

    ReporteTarjeta(
        titulo = "Distribución por categoría"
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(

                selected = tipo == TipoMovimiento.GASTO,

                onClick = {

                    onTipoChange(TipoMovimiento.GASTO)
                },

                modifier = Modifier.weight(1f),

                label = {

                    Box(

                        modifier = Modifier.fillMaxWidth(),

                        contentAlignment = Alignment.Center
                    ) {

                        Text("Gastos")
                    }
                }
            )

            FilterChip(

                selected = tipo == TipoMovimiento.INGRESO,

                onClick = {

                    onTipoChange(TipoMovimiento.INGRESO)
                },

                modifier = Modifier.weight(1f),

                label = {

                    Box(

                        modifier = Modifier.fillMaxWidth(),

                        contentAlignment = Alignment.Center
                    ) {

                        Text("Ingresos")
                    }
                }
            )
        }

        if (
            categorias.isEmpty() ||
            totalCentimos <= 0L
        ) {

            MoniEmptyState(

                titulo = if (tipo == TipoMovimiento.GASTO) {

                    "Sin gastos registrados"

                } else {

                    "Sin ingresos registrados"
                },

                descripcion =
                    "No hay movimientos de este tipo en el periodo seleccionado.",

                simbolo = "S/"
            )

        } else {

            GraficoAnilloReporte(

                categorias = categorias,

                totalCentimos = totalCentimos,

                tipo = tipo
            )

            HorizontalDivider()

            categorias.forEach { categoria ->

                FilaCategoriaReporte(
                    categoria = categoria
                )
            }
        }
    }
}

// ==========================================
// GRAFICO CIRCULAR
// ==========================================

@Composable
private fun GraficoAnilloReporte(

    categorias: List<ReporteCategoria>,

    totalCentimos: Long,

    tipo: TipoMovimiento

) {

    val colores = categorias.map {

        CategoriaColorUtils.obtenerColor(
            it.colorCategoria
        )
    }

    val colorFondo =
        MaterialTheme.colorScheme.surfaceVariant

    Box(

        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),

        contentAlignment = Alignment.Center
    ) {

        Canvas(

            modifier = Modifier.size(220.dp)

        ) {

            val grosor = 28.dp.toPx()

            val diametro =
                size.minDimension - grosor

            val origen = Offset(

                x = (size.width - diametro) / 2f,

                y = (size.height - diametro) / 2f
            )

            val dimensiones = Size(
                diametro,
                diametro
            )

            // Dibujar fondo
            drawArc(

                color = colorFondo,

                startAngle = 0f,

                sweepAngle = 360f,

                useCenter = false,

                topLeft = origen,

                size = dimensiones,

                style = Stroke(width = grosor)
            )

            var anguloInicial = -90f

            var acumulado = 0f

            categorias.forEachIndexed { indice, categoria ->

                val angulo = if (
                    indice == categorias.lastIndex
                ) {

                    360f - acumulado

                } else {

                    (
                            categoria.montoCentimos.toDouble() /
                                    totalCentimos.toDouble() *
                                    360.0
                            ).toFloat()
                }.coerceIn(
                    0f,
                    (360f - acumulado).coerceAtLeast(0f)
                )

                drawArc(

                    color = colores[indice],

                    startAngle = anguloInicial,

                    sweepAngle = angulo,

                    useCenter = false,

                    topLeft = origen,

                    size = dimensiones,

                    style = Stroke(width = grosor)
                )

                anguloInicial += angulo

                acumulado += angulo
            }
        }

        // Texto central del grafico
        Column(

            modifier = Modifier.width(140.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = if (tipo == TipoMovimiento.GASTO) {

                    "Gastos totales"

                } else {

                    "Ingresos totales"
                },

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme.colorScheme
                    .onSurfaceVariant,

                textAlign = androidx.compose.ui.text.style
                    .TextAlign.Center
            )

            Text(

                text = MonedaUtils.formatear(
                    totalCentimos
                ),

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold,

                textAlign = androidx.compose.ui.text.style
                    .TextAlign.Center
            )
        }
    }
}

// ==========================================
// LEYENDA DE CATEGORIAS
// ==========================================

@Composable
private fun FilaCategoriaReporte(

    categoria: ReporteCategoria

) {

    val color = CategoriaColorUtils.obtenerColor(
        categoria.colorCategoria
    )

    Column(

        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Box(

                modifier = Modifier
                    .size(12.dp)
                    .background(color, CircleShape)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = categoria.nombreCategoria,

                    fontWeight = FontWeight.Medium
                )

                Text(

                    text = if (
                        categoria.cantidadMovimientos == 1
                    ) {

                        "1 movimiento"

                    } else {

                        "${categoria.cantidadMovimientos} movimientos"
                    },

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }

            Column(

                horizontalAlignment = Alignment.End
            ) {

                Text(
                    text = MonedaUtils.formatear(
                        categoria.montoCentimos
                    ),

                    fontWeight = FontWeight.SemiBold
                )

                Text(

                    text = formatearPorcentajeReporte(
                        categoria.porcentaje
                    ),

                    style = MaterialTheme.typography.bodySmall,

                    color = MaterialTheme.colorScheme
                        .onSurfaceVariant
                )
            }
        }

        LinearProgressIndicator(

            progress = {
                (categoria.porcentaje / 100.0)
                    .coerceIn(0.0, 1.0)
                    .toFloat()
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),

            color = color,

            trackColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

// ==========================================
// EVOLUCION DE INGRESOS Y GASTOS
// ==========================================

@Composable
fun TarjetaEvolucionReporte(

    meses: List<ReporteMensual>

) {

    val colorIngreso =
        MaterialTheme.colorScheme.tertiary

    val colorGasto =
        MaterialTheme.colorScheme.error

    val colorGuia =
        MaterialTheme.colorScheme.outlineVariant

    ReporteTarjeta(

        titulo = "Evolución mensual",

        subtitulo = "Ingresos y gastos de los últimos seis meses"

    ) {

        if (
            meses.isEmpty() ||
            meses.none {

                it.ingresosCentimos > 0L ||
                        it.gastosCentimos > 0L
            }
        ) {

            Text(
                text = "No hay movimientos en los periodos consultados.",

                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            return@ReporteTarjeta
        }

        val maximo = meses.maxOf {

            maxOf(
                it.ingresosCentimos,
                it.gastosCentimos
            )
        }.coerceAtLeast(1L)

        Text(

            text = "Escala máxima: " +
                    MonedaUtils.formatear(maximo),

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Canvas(

            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)

        ) {

            val anchoGrupo =
                size.width / meses.size.toFloat()

            val anchoBarra = anchoGrupo * 0.26f

            val separacion = anchoGrupo * 0.08f

            // Lineas horizontales de referencia
            for (i in 0..4) {

                val y = size.height * i / 4f

                drawLine(

                    color = colorGuia,

                    start = Offset(0f, y),

                    end = Offset(size.width, y),

                    strokeWidth = 1.dp.toPx()
                )
            }

            meses.forEachIndexed { indice, mes ->

                val centro =
                    anchoGrupo * (indice + 0.5f)

                val altoIngreso = (

                        mes.ingresosCentimos.toDouble() /
                                maximo.toDouble()

                        ).toFloat() * size.height

                val altoGasto = (

                        mes.gastosCentimos.toDouble() /
                                maximo.toDouble()

                        ).toFloat() * size.height

                if (altoIngreso > 0f) {

                    drawRoundRect(

                        color = colorIngreso,

                        topLeft = Offset(

                            centro -
                                    separacion / 2f -
                                    anchoBarra,

                            size.height - altoIngreso
                        ),

                        size = Size(
                            anchoBarra,
                            altoIngreso
                        ),

                        cornerRadius = CornerRadius(
                            2.dp.toPx()
                        )
                    )
                }

                if (altoGasto > 0f) {

                    drawRoundRect(

                        color = colorGasto,

                        topLeft = Offset(

                            centro + separacion / 2f,

                            size.height - altoGasto
                        ),

                        size = Size(
                            anchoBarra,
                            altoGasto
                        ),

                        cornerRadius = CornerRadius(
                            2.dp.toPx()
                        )
                    )
                }
            }
        }

        EtiquetasMesesReporte(meses)

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.Center
        ) {

            LeyendaGrafico(
                color = colorIngreso,
                etiqueta = "Ingresos"
            )

            Spacer(
                modifier = Modifier.width(16.dp)
            )

            LeyendaGrafico(
                color = colorGasto,
                etiqueta = "Gastos"
            )
        }

        HorizontalDivider()

        // Valores exactos del grafico
        meses.forEach { mes ->

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = formatearPeriodoReporte(
                        mes.periodo
                    ),

                    fontWeight = FontWeight.SemiBold,

                    style = MaterialTheme.typography.bodyMedium
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(

                        text = "I: " +
                                MonedaUtils.formatear(
                                    mes.ingresosCentimos
                                ),

                        modifier = Modifier.weight(1f),

                        color = colorIngreso,

                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(

                        text = "G: " +
                                MonedaUtils.formatear(
                                    mes.gastosCentimos
                                ),

                        modifier = Modifier.weight(1f),

                        color = colorGasto,

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

// ==========================================
// EVOLUCION DEL BALANCE
// ==========================================

@Composable
fun TarjetaEvolucionBalance(

    meses: List<ReporteMensual>

) {

    val colorLinea =
        MaterialTheme.colorScheme.primary

    val colorGuia =
        MaterialTheme.colorScheme.outlineVariant

    val colorCero =
        MaterialTheme.colorScheme.onSurfaceVariant

    val colorPositivo =
        MaterialTheme.colorScheme.tertiary

    val colorNegativo =
        MaterialTheme.colorScheme.error

    ReporteTarjeta(

        titulo = "Evolución del balance",

        subtitulo = "Diferencia entre ingresos y gastos de cada mes"

    ) {

        if (
            meses.isEmpty() ||
            meses.none { it.tieneMovimientos }
        ) {

            Text(
                text = "Aún no hay información para mostrar."
            )

            return@ReporteTarjeta
        }

        val valores = meses.map {
            it.balanceCentimos
        }

        val minimo = minOf(
            valores.minOrNull() ?: 0L,
            0L
        ).toDouble()

        val maximo = maxOf(
            valores.maxOrNull() ?: 0L,
            0L
        ).toDouble()

        val rango = (maximo - minimo)
            .coerceAtLeast(1.0)

        Text(

            text = "Máximo: " +
                    MonedaUtils.formatear(maximo.toLong()),

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Canvas(

            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)

        ) {

            val margen = 10.dp.toPx()

            val altoUtil =
                (size.height - margen * 2)
                    .coerceAtLeast(1f)

            val anchoGrupo =
                size.width / meses.size.toFloat()

            fun obtenerY(valor: Double): Float {

                return margen + (

                        (maximo - valor) / rango

                        ).toFloat() * altoUtil
            }

            for (i in 0..4) {

                val y = margen + altoUtil * i / 4f

                drawLine(

                    color = colorGuia,

                    start = Offset(0f, y),

                    end = Offset(size.width, y),

                    strokeWidth = 1.dp.toPx()
                )
            }

            // Linea horizontal que representa saldo cero
            val yCero = obtenerY(0.0)

            drawLine(

                color = colorCero,

                start = Offset(0f, yCero),

                end = Offset(size.width, yCero),

                strokeWidth = 1.5.dp.toPx()
            )

            val puntos = valores.mapIndexed { indice, valor ->

                Offset(

                    x = anchoGrupo * (indice + 0.5f),

                    y = obtenerY(valor.toDouble())
                )
            }

            val trayectoria = Path().apply {

                puntos.forEachIndexed { indice, punto ->

                    if (indice == 0) {

                        moveTo(punto.x, punto.y)

                    } else {

                        lineTo(punto.x, punto.y)
                    }
                }
            }

            drawPath(

                path = trayectoria,

                color = colorLinea,

                style = Stroke(
                    width = 2.5.dp.toPx()
                )
            )

            puntos.forEachIndexed { indice, punto ->

                drawCircle(

                    color = if (valores[indice] >= 0L) {

                        colorPositivo

                    } else {

                        colorNegativo
                    },

                    radius = 4.dp.toPx(),

                    center = punto
                )
            }
        }

        Text(

            text = "Mínimo: " +
                    MonedaUtils.formatear(minimo.toLong()),

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        EtiquetasMesesReporte(meses)

        LeyendaGrafico(

            color = colorCero,

            etiqueta = "Línea de referencia: balance cero"
        )

        HorizontalDivider()

        // Detalle numerico de los balances
        meses.forEach { mes ->

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(

                    text = formatearPeriodoReporte(
                        mes.periodo
                    ),

                    modifier = Modifier.weight(1f),

                    style = MaterialTheme.typography.bodySmall
                )

                Text(

                    text = MonedaUtils.formatear(
                        mes.balanceCentimos
                    ),

                    color = if (
                        mes.balanceCentimos >= 0L
                    ) {

                        colorPositivo

                    } else {

                        colorNegativo
                    },

                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ==========================================
// COMPONENTES AUXILIARES
// ==========================================

@Composable
private fun EtiquetasMesesReporte(

    meses: List<ReporteMensual>

) {

    val formato = DateTimeFormatter.ofPattern(

        "MMM",

        Locale.forLanguageTag("es-PE")
    )

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {

        meses.forEach { mes ->

            Box(

                modifier = Modifier.weight(1f),

                contentAlignment = Alignment.Center
            ) {

                Text(

                    text = mes.periodo.format(formato)
                        .replace(".", "")
                        .take(3)
                        .replaceFirstChar {
                            it.uppercase()
                        },

                    style = MaterialTheme.typography.labelSmall,

                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LeyendaGrafico(

    color: Color,

    etiqueta: String

) {

    Row(

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(6.dp)
    ) {

        Box(

            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )

        Text(

            text = etiqueta,

            style = MaterialTheme.typography.bodySmall
        )
    }
}