package com.enleam.moni.util

import androidx.compose.ui.graphics.Color

object CategoriaColorUtils {

    const val COLOR_PREDETERMINADO = "#64748B"

    val coloresDisponibles = listOf(
        "#16A34A",
        "#059669",
        "#0D9488",
        "#14B8A6",
        "#06B6D4",
        "#3B82F6",
        "#6366F1",
        "#8B5CF6",
        "#A855F7",
        "#EC4899",
        "#EF4444",
        "#F97316",
        "#EAB308",
        "#64748B",
        "#475569",
        "#92400E"
    )

    fun obtenerColor(codigo: String?): Color {

        return try {

            Color(
                android.graphics.Color.parseColor(
                    codigo ?: COLOR_PREDETERMINADO
                )
            )

        } catch (_: IllegalArgumentException) {

            Color(0xFF64748B)
        }
    }
}