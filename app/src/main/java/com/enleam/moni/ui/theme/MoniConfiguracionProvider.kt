package com.enleam.moni.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enleam.moni.data.repository.ConfiguracionRepository
import com.enleam.moni.domain.models.ConfiguracionMoni
import com.enleam.moni.domain.models.TemaMoni

data class ControlConfiguracionMoni(

    val estado: ConfiguracionMoni,

    val cambiarTema: (TemaMoni) -> Unit,

    val cambiarOcultarImportes: (Boolean) -> Unit,

    val restablecerConfiguracion: () -> Unit
)

val LocalConfiguracionMoni =
    compositionLocalOf<ControlConfiguracionMoni> {

        error("La configuración de Moni no está disponible")
    }

// ==========================================
// PROVEEDOR GLOBAL DE CONFIGURACION
// ==========================================

@Composable
fun MoniConConfiguracion(

    content: @Composable () -> Unit

) {

    val context =
        LocalContext.current.applicationContext

    val repository = remember(context) {

        ConfiguracionRepository(context)
    }

    val configuracion by repository.estado
        .collectAsStateWithLifecycle()

    val sistemaOscuro = isSystemInDarkTheme()

    val temaOscuro = configuracion.tema
        .resolverTemaOscuro(sistemaOscuro)

    val control = remember(
        configuracion,
        repository
    ) {

        ControlConfiguracionMoni(

            estado = configuracion,

            cambiarTema =
                repository::cambiarTema,

            cambiarOcultarImportes =
                repository::cambiarOcultarImportes,

            restablecerConfiguracion =
                repository::restablecerConfiguracion
        )
    }

    CompositionLocalProvider(

        LocalConfiguracionMoni provides control

    ) {

        MoniTheme(

            darkTheme = temaOscuro,

            content = content
        )
    }
}