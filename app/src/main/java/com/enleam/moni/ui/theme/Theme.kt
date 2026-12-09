package com.enleam.moni.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta para el modo claro
private val LightColorScheme = lightColorScheme(

    primary = MoniPrimary,
    onPrimary = Color.White,

    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF134E4A),

    secondary = MoniSecondary,
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFDCECE7),
    onSecondaryContainer = LightText,

    tertiary = LightIncome,
    onTertiary = Color.White,

    tertiaryContainer = Color(0xFFDCFCE7),
    onTertiaryContainer = Color(0xFF14532D),

    background = LightBackground,
    onBackground = LightText,

    surface = LightSurface,
    onSurface = LightText,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF0F5F3),
    surfaceContainer = Color(0xFFE8F0ED),
    surfaceContainerHigh = Color(0xFFE2EBE7),
    surfaceContainerHighest = Color(0xFFDCE6E2),

    outline = LightOutline,
    outlineVariant = Color(0xFFCDDAD5),

    error = LightExpense,
    onError = Color.White,

    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

// Paleta para el modo oscuro
private val DarkColorScheme = darkColorScheme(

    primary = MoniAccent,
    onPrimary = Color(0xFF042F2E),

    primaryContainer = MoniSecondary,
    onPrimaryContainer = Color(0xFFCCFBF1),

    secondary = Color(0xFF99F6E4),
    onSecondary = Color(0xFF134E4A),

    secondaryContainer = Color(0xFF25433B),
    onSecondaryContainer = Color(0xFFDCECE7),

    tertiary = DarkIncome,
    onTertiary = Color(0xFF052E16),

    tertiaryContainer = Color(0xFF14532D),
    onTertiaryContainer = Color(0xFFDCFCE7),

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    surfaceContainerLowest = Color(0xFF0B1211),
    surfaceContainerLow = Color(0xFF15201E),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = Color(0xFF22332E),
    surfaceContainerHighest = DarkSurfaceVariant,

    outline = DarkOutline,
    outlineVariant = Color(0xFF3F554D),

    error = DarkExpense,
    onError = Color(0xFF7F1D1D),

    errorContainer = Color(0xFF451A1A),
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun MoniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {

        DarkColorScheme

    } else {

        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MoniShapes,
        content = content
    )
}